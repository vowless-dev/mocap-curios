package net.vowless.mocapcurios.test;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.registries.RegisterEvent;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.common.network.client.CPacketToggleRender;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/** Items and slots of Curios for the test. */
@EventBusSubscriber(modid = "mocap_curios", value = Dist.CLIENT)
public class TestSlots
{
	static final String HEAD = "head", BACK = "back", RING = "ring", SPECIAL = "special";
	static final boolean COSMETICS = true;
	static final List<String> DRAWN = List.of("[head0]", "[back0, head0]", "[head0]", "[back0, head0]", "[back0, head0 cosmetic]");
	static Item CROWN, PACK;
	static final Map<Integer, TreeSet<String>> rendered = new ConcurrentHashMap<>();
	static volatile int actorTicks = 0, playerTicks = 0;

	@SubscribeEvent public static void register(RegisterEvent event)
	{
		event.register(Registries.ITEM, ResourceLocation.parse("mocap_curios:crown"), () -> CROWN = new Trinket("crown"));
		event.register(Registries.ITEM, ResourceLocation.parse("mocap_curios:pack"), () -> PACK = new Trinket("pack"));
	}

	@SubscribeEvent public static void setup(FMLClientSetupEvent event)
	{
		ICurioRenderer.register(CROWN, BlockRenderer::new);
		ICurioRenderer.register(PACK, BlockRenderer::new);
	}

	static Map<String, ItemStack> worn(Player player)
	{
		Map<String, ItemStack> map = new TreeMap<>();
		CuriosApi.getCuriosInventory(player).ifPresent((inventory) -> inventory.getCurios().forEach((slot, handler) ->
		{
			for (int i = 0; i < handler.getSlots(); i++)
			{
				String hidden = handler.getRenders().get(i) ? "" : " hidden";
				ItemStack stack = handler.getStacks().getStackInSlot(i), cosmetic = handler.getCosmeticStacks().getStackInSlot(i);
				if (!stack.isEmpty()) { map.put(slot + i + hidden, stack); }
				if (!cosmetic.isEmpty()) { map.put(slot + i + " cosmetic" + hidden, cosmetic); }
			}
		}));
		return map;
	}

	static boolean hasSlot(Player player, String slot)
	{
		return CuriosSlotTypes.getDefaultPlayerSlotTypes(player.level().isClientSide()).containsKey(slot);
	}

	static void put(ServerPlayer player, String slot, int index, boolean cosmetic, ItemStack stack)
	{
		var handler = CuriosApi.getCuriosInventory(player).orElseThrow().getStacksHandler(slot).orElseThrow();
		(cosmetic ? handler.getCosmeticStacks() : handler.getStacks()).setStackInSlot(index, stack);
	}

	/** Like clicking the button in the inventory. */
	static void toggleFromClient(String slot, int index)
	{
		ClientPacketDistributor.sendToServer(new CPacketToggleRender(slot, index));
	}

	static Map<String, String> dataPack()
	{
		return Map.of("data/testpack/curios/slots/special.json", "{ \"size\": 1 }",
				"data/testpack/curios/entities/special.json", "{ \"entities\": [\"player\"], \"slots\": [\"special\"] }");
	}

	/** Gives health and two more rings. */
	static class Trinket extends Item implements ICurioItem
	{
		Trinket(String name) { super(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, ResourceLocation.parse("mocap_curios:" + name)))); }

		@Override public void curioTick(SlotContext ctx, ItemStack stack)
		{
			if (ctx.entity().level().isClientSide()) { return; }
			if (ctx.entity().getClass() == ServerPlayer.class) { playerTicks++; }
			else { actorTicks++; }
		}

		@Override public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack)
		{
			if (this != CROWN) { return CurioAttributeModifiers.EMPTY; }
			ResourceLocation id = ResourceLocation.parse("mocap_curios:crown");
			return CurioAttributeModifiers.builder()
					.addModifier(Attributes.MAX_HEALTH, new AttributeModifier(id, 4.0, AttributeModifier.Operation.ADD_VALUE))
					.addSlotModifier(RING, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE)).build();
		}
	}

	/** Gold on the head, diamond on the back. */
	static class BlockRenderer implements ICurioRenderer
	{
		@Override public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(ItemStack stack, SlotContext ctx, PoseStack poses,
				SubmitNodeCollector buffers, int light, S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float headYaw, float headPitch)
		{
			rendered.computeIfAbsent(ctx.entity().getId(), (id) -> new TreeSet<>()).add(ctx.identifier() + ctx.index() + (ctx.cosmetic() ? " cosmetic" : ""));
			draw(stack.getItem() == CROWN, poses, buffers, light);
		}
	}

	static void draw(boolean crown, PoseStack poses, SubmitNodeCollector buffers, int light)
	{
		poses.pushPose();
		poses.translate(0.0f, crown ? -0.75f : 0.3f, crown ? 0.0f : 0.35f);
		poses.mulPose(Axis.XP.rotationDegrees(180.0f));
		poses.scale(0.8f, 0.8f, 0.8f);
		ItemStackRenderState item = new ItemStackRenderState();
		Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, new ItemStack(crown ? Items.GOLD_BLOCK : Items.DIAMOND_BLOCK), ItemDisplayContext.FIXED,
				Minecraft.getInstance().level, null, 0);
		item.submit(poses, buffers, light, OverlayTexture.NO_OVERLAY, 0);
		poses.popPose();
	}
}
