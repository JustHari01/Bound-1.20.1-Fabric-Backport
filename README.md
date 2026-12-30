# Bound! (UNOFFICIAL)

Missed a ledge? Press **sneak in midair** to jump again. Bound I grants one extra jump, Bound II grants two and Bound III grants three. Holding sneak can use another charge every seven ticks. Land to recharge.

## Finding and using Bound

Minecraft 1.20.1 predates Ominous Vaults. In this backport each newly generated Ancient City chest has a 12.5% chance to include a Bound I, II or III book. Apply it to boots at an anvil. Bound reduces fall damage and cannot be combined with Feather Falling.

Start your jump without holding sneak. You need more than three hunger icons. The effect is disabled while climbing, riding, flying or in water or lava.

## Installation

Install this JAR and Fabric API on both the client and server with Fabric Loader 0.16.14 or newer and Java 17 or later. Back up your world before adding or removing enchantments.

This edition follows the sneak controls of version 1.4. The server applies upward velocity directly. Cloud and poof particles and a slime jump sound replace effects unavailable in 1.20.1.

## Credits

Independent Java adaptation of [Bound! by maybejake](https://modrinth.com/project/bound), based on [the MIT-licensed 1.4 release](https://github.com/maybejake/bound/tree/83a9125f46b54847c61ac8a92df6aed4263b7563). [Backport source and issues](https://github.com/JustHari01/Bound-1.20.1-Fabric-Backport).

AI tools assisted with porting, testing, icon design and documentation.

## Build

Run `gradle build` with Gradle 8.14.3 and JDK 21. The remapped JAR targets Java 17.
