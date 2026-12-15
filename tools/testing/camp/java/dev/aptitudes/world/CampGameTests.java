package dev.aptitudes.world;

import com.mojang.authlib.GameProfile;
import dev.aptitudes.dungeon.CampLayout;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class CampGameTests implements FabricGameTest {
	@GameTest(templateName = EMPTY_STRUCTURE)
	public void campAlarmChecksSightAndAlertsLateMembersOnlyWithinTheirSite(TestContext context) {
		var world = context.getWorld();
		var site = context.getAbsolutePos(new BlockPos(5, 1, 5));
		var occupants = new ArrayList<MobEntity>();
		var player = connectAndPlace(context);
		try {
			var sentry = place(context, occupants, CampEncounters.Role.SENTRY, site, 7, 5);
			var sleeper = place(context, occupants, CampEncounters.Role.SLEEPER, site, 8, 6);
			var neighbor = place(context, occupants, CampEncounters.Role.SLEEPER, site.up(10), 8, 7);
			for (int y = 1; y <= 3; y++) context.setBlockState(5, y, 5, Blocks.STONE);
			CampEncounters.scan(world, List.of(player));
			context.assertTrue(sleeper.isAiDisabled(), "La pared corta el aviso");

			for (int y = 1; y <= 3; y++) context.setBlockState(5, y, 5, Blocks.AIR);
			context.assertTrue(sentry.canSee(player), "El centinela ve el acceso abierto");
			player.changeGameMode(GameMode.CREATIVE);
			CampEncounters.scan(world, List.of(player));
			context.assertTrue(sleeper.isAiDisabled(), "El modo creativo no provoca la alarma");

			player.changeGameMode(GameMode.SURVIVAL);
			CampEncounters.scan(world, List.of(player));
			context.assertTrue(!sleeper.isAiDisabled() && sleeper.getTarget() == player, "El aviso despierta al grupo");
			context.assertTrue(neighbor.isAiDisabled(), "El aviso respeta el campamento de origen");

			sentry.discard();
			for (int y = 1; y <= 3; y++) {
				context.setBlockState(5, y, 5, Blocks.STONE);
				context.setBlockState(5, y, 6, Blocks.STONE);
			}
			context.assertTrue(!sleeper.canSee(player), "El jugador dobló una esquina tras el primer aviso");
			var late = place(context, occupants, CampEncounters.Role.GUARD, site, 11, 5);
			context.assertTrue(late.isAiDisabled(), "El refuerzo empieza como guardia dormido");
			CampEncounters.scan(world, List.of(player));
			context.assertTrue(!late.isAiDisabled() && late.getTarget() == player, "Un miembro alertado retransmite el aviso");
			context.assertTrue(neighbor.isAiDisabled(), "La retransmisión se queda en el mismo campamento");
			context.complete();
		} finally {
			for (var mob : occupants) mob.discard();
			world.getServer().getPlayerManager().remove(player);
		}
	}

	private static MobEntity place(TestContext context, List<MobEntity> occupants, CampEncounters.Role role,
			BlockPos site, int x, int z) {
		var world = context.getWorld();
		var mob = EntityType.ZOMBIE.create(world);
		if (mob == null) throw new IllegalStateException("No se pudo crear el zombi de prueba");
		var pos = context.getAbsolute(new Vec3d(x + 0.5, 1, z + 0.5));
		mob.refreshPositionAndAngles(pos.x, pos.y, pos.z, 0, 0);
		mob.setPersistent();
		CampEncounters.mark(mob, CampLayout.Kind.DESERTER, role, site);
		world.spawnEntity(mob);
		occupants.add(mob);
		return mob;
	}

	private static ServerPlayerEntity connectAndPlace(TestContext context) {
		var player = connect(context.getWorld());
		var pos = context.getAbsolute(new Vec3d(2.5, 1, 5.5));
		player.refreshPositionAndAngles(pos.x, pos.y, pos.z, 0, 0);
		return player;
	}

	static ServerPlayerEntity connect(ServerWorld world) {
		UUID id = UUID.randomUUID();
		var profile = new GameProfile(id, "camp_" + id.toString().substring(0, 8));
		var data = ConnectedClientData.createDefault(profile, false);
		var player = new ServerPlayerEntity(world.getServer(), world, profile, data.syncedOptions());
		var connection = new ClientConnection(NetworkSide.SERVERBOUND);
		new EmbeddedChannel(connection);
		world.getServer().getPlayerManager().onPlayerConnect(connection, player, data);
		player.changeGameMode(GameMode.SURVIVAL);
		return player;
	}
}
