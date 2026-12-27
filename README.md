# Mocap Plus - Curios

Makes items in [Curios](https://modrinth.com/mod/curios) slots show up in mocap recordings, also cosmetic and hidden ones. Actors put them on and take them off like the recorded player, but the items have no effects.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), Curios and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

## Building

Put the Mocap Plus and Curios jars in `libs/neoforge` and run `gradlew build`. `gradlew runClient -PclientTest` tests it in the game. Each Minecraft version is on its own branch.
