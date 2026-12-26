package net.vowless.mocapcurios.test;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = "mocap_curios", value = Dist.CLIENT)
public class TestEvents
{
	@SubscribeEvent public static void onClientTick(ClientTickEvent.Post event)
	{
		SlotTest.clientTick();
	}

	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(ServerTickEvent.Post event)
	{
		SlotTest.serverTick(event.getServer());
	}
}
