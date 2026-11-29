package net.apocalypse.careunite.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.PlayerEvolution;
import net.apocalypse.careunite.core.PlayerEvolution.Nexus;
import net.apocalypse.careunite.core.PlayerEvolution.Node;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.network.CaerulaArborModVariables.PlayerVariables;
import net.apocalypse.careunite.network.PlayerEvoButtonMessage;
import net.apocalypse.careunite.world.inventory.PlayerEvoMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.function.BooleanSupplier;

public class PlayerEvoScreen extends AbstractContainerScreen<PlayerEvoMenu> {
	private static final String LABEL_PREFIX = "p_evo." + CaerulaArborMod.MODID + ".";
	private static final String SELECTED_NODE = "showcasingEvoNode";
	private static final String LEARN_TOOLTIP = "gui." + CaerulaArborMod.MODID + ".player_evo.tooltip_click_to_learn_the_node";
	private static final int RANK_SPACING = 22;

	private static final List<Branch> SANITY_BRANCHES = List.of(Branch.DEFENSE, Branch.RESISTANCE, Branch.SPEED, Branch.SANITY);
	private static final List<Branch> LIGHT_BRANCHES = List.of(Branch.DAMAGE, Branch.LESS_DAMAGE, Branch.BARRIER, Branch.DODGE);
	private static final List<Branch> ATTACK_BRANCHES = List.of(Branch.REAL_DAMAGE, Branch.HEAL_DAMAGE, Branch.WORSE_BREAK);
	private static final List<Branch> SHIELD_BRANCHES = List.of(Branch.EUNECTES, Branch.LESS_ARMOR);

	private final Player player;
	private final int menuX, menuY, menuZ;

	public PlayerEvoScreen(PlayerEvoMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		player = menu.entity;
		menuX = menu.x;
		menuY = menu.y;
		menuZ = menu.z;
		imageWidth = Sprite.BACKGROUND.width;
		imageHeight = Sprite.BACKGROUND.height;
	}

	private PlayerVariables getPlayerVariables() {
		return player.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(PlayerVariables::new);
	}

	@Override
	public void init() {
		super.init();
		addButton(new ButtonLayout(0, "nexus_no_rejection", 10, 44, 16, 16), null);
		addButton(new ButtonLayout(1, "checkbox", 270, 176, 26, 12), null);
		addButton(new ButtonLayout(2, "nexus_regnr_sanity", 38, 44, 16, 16), () -> Nexus.NO_REJECTION.isSelected(player));
		addBranches(SANITY_BRANCHES, () -> Nexus.REG_SANITY.isSelected(player));
		addButton(new ButtonLayout(19, "nexus_regnr_lights", 166, 45, 16, 16), () -> hasCompletedBranch(SANITY_BRANCHES));
		addBranches(LIGHT_BRANCHES, () -> Nexus.REG_LIGHTS.isSelected(player));
		addButton(new ButtonLayout(36, "nexus_perc_attack", 22, 128, 16, 16), () -> hasCompletedBranch(LIGHT_BRANCHES));
		addBranches(ATTACK_BRANCHES, () -> Nexus.PERC_DAMAGE.isSelected(player));
		addButton(new ButtonLayout(49, "nexus_expo_shield", 150, 130, 16, 16), () -> hasCompletedBranch(ATTACK_BRANCHES));
		addBranches(SHIELD_BRANCHES, () -> Nexus.EXPO_SHIELD.isSelected(player));
	}

	private boolean hasCompletedBranch(List<Branch> branches) {
		boolean completed = false;
		for (Branch branch : branches) {
			if (branch.node.level(player) >= PlayerEvolution.MAX_RANK) {
				completed = true;
				break;
			}
		}
		return completed;
	}

	private void addBranches(List<Branch> branches, BooleanSupplier nexusUnlocked) {
		for (Branch branch : branches) {
			for (int index = 0; index < PlayerEvolution.MAX_RANK; index++) {
				int requiredRank = index;
				String texture = index == 0 ? branch.texture : branch.texture + index;
				ButtonLayout layout = new ButtonLayout(branch.firstId + index, texture, branch.x + index * RANK_SPACING, branch.y, 12, 12);
				addButton(layout, index == 0 ? nexusUnlocked : () -> branch.node.level(player) >= requiredRank);
			}
		}
	}

	private void addButton(ButtonLayout layout, BooleanSupplier prerequisite) {
		String name = "imagebutton_player_evo_" + layout.texture;
		ResourceLocation texture = new ResourceLocation(CaerulaArborMod.MODID, "textures/screens/atlas/" + name + ".png");
		BooleanSupplier available = () -> prerequisite == null || player != null && prerequisite.getAsBoolean();
		ImageButton button = new ImageButton(leftPos + layout.x, topPos + layout.y, layout.width, layout.height, 0, 0,
				layout.height, texture, layout.width, layout.height * 2, pressed -> {
			if (available.getAsBoolean()) {
				CaerulaArborMod.PACKET_HANDLER.sendToServer(new PlayerEvoButtonMessage(layout.id, menuX, menuY, menuZ));
				PlayerEvoButtonMessage.handleButtonAction(player, layout.id, menuX, menuY, menuZ);
			}
		}) {
			@Override
			public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
				if (prerequisite != null) {
					visible = available.getAsBoolean();
				}
				super.renderWidget(graphics, mouseX, mouseY, partialTick);
			}
		};
		PlayerEvoMenu.guistate.put("button:" + name, button);
		addRenderableWidget(button);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
		if (player != null && !player.getPersistentData().getString(SELECTED_NODE).isEmpty()
				&& mouseX > leftPos + 270 && mouseX < leftPos + 296 && mouseY > topPos + 177 && mouseY < topPos + 188) {
			graphics.renderTooltip(font, Component.translatable(LEARN_TOOLTIP), mouseX, mouseY);
		}
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		Sprite.BACKGROUND.draw(graphics, leftPos, topPos);
		if (player != null) {
			if (Nexus.NO_REJECTION.isSelected(player)) {
				Sprite.CHECK.draw(graphics, leftPos + 26, topPos + 43);
			}
			if (Nexus.NO_REJECTION.isSelected(player)) {
				Sprite.SHORT.draw(graphics, leftPos + 30, topPos + 51);
			}
			if (Nexus.REG_SANITY.isSelected(player)) {
				Sprite.QUAD.draw(graphics, leftPos + 58, topPos + 14);
			}
			if (Nexus.REG_SANITY.isSelected(player)) {
				Sprite.CHECK.draw(graphics, leftPos + 54, topPos + 43);
			}
			drawBranches(graphics, SANITY_BRANCHES);
			if (hasCompletedBranch(SANITY_BRANCHES)) {
				Sprite.QUAD_REVERSE.draw(graphics, leftPos + 153, topPos + 15);
			}
			if (Nexus.REG_LIGHTS.isSelected(player)) {
				Sprite.QUAD.draw(graphics, leftPos + 186, topPos + 15);
			}
			if (Nexus.REG_LIGHTS.isSelected(player)) {
				Sprite.CHECK.draw(graphics, leftPos + 182, topPos + 44);
			}
			drawBranches(graphics, LIGHT_BRANCHES);
			if (hasCompletedBranch(LIGHT_BRANCHES)) {
				Sprite.QUAD_REVERSE.draw(graphics, leftPos + 281, topPos + 16);
			}
			if (hasCompletedBranch(LIGHT_BRANCHES)) {
				Sprite.SHORT.draw(graphics, leftPos + 14, topPos + 135);
			}
			if (Nexus.PERC_DAMAGE.isSelected(player)) {
				Sprite.CHECK.draw(graphics, leftPos + 38, topPos + 127);
			}
			if (Nexus.PERC_DAMAGE.isSelected(player)) {
				Sprite.TRIPLE.draw(graphics, leftPos + 42, topPos + 110);
			}
			drawBranches(graphics, ATTACK_BRANCHES);
			if (hasCompletedBranch(ATTACK_BRANCHES)) {
				Sprite.TRIPLE_REVERSE.draw(graphics, leftPos + 137, topPos + 111);
			}
			if (Nexus.EXPO_SHIELD.isSelected(player)) {
				Sprite.DOUBLE.draw(graphics, leftPos + 170, topPos + 123);
			}
			if (Nexus.EXPO_SHIELD.isSelected(player)) {
				Sprite.CHECK.draw(graphics, leftPos + 166, topPos + 129);
			}
			drawBranches(graphics, SHIELD_BRANCHES);
			// The final connector checks the armor branch twice, not the Eunectes branch.
			if (Node.LESS_ARMOR.level(player) >= PlayerEvolution.MAX_RANK || Node.LESS_ARMOR.level(player) >= PlayerEvolution.MAX_RANK) {
				Sprite.DOUBLE_REVERSE.draw(graphics, leftPos + 265, topPos + 124);
			}
		}
		RenderSystem.disableBlend();
	}

	private void drawBranches(GuiGraphics graphics, List<Branch> branches) {
		for (Branch branch : branches) {
			// The resistance row's bar follows defense, but its checks follow resistance.
			Branch barSource = branch == Branch.RESISTANCE ? Branch.DEFENSE : branch;
			if (barSource.node.level(player) >= 1) {
				Sprite.RANK_BAR.draw(graphics, leftPos + branch.x + 12, topPos + branch.y + 9);
			}
			for (int rank = 1; rank <= PlayerEvolution.MAX_RANK; rank++) {
				if (branch.node.level(player) >= rank) {
					int x = branch.x + 12 + (rank - 1) * RANK_SPACING;
					if (branch == Branch.LESS_DAMAGE && rank == 2) {
						x--;
					}
					Sprite.CHECK.draw(graphics, leftPos + x, topPos + branch.y - 1);
				}
			}
		}
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		String title = "", description = "", quantity = "", quality = "", detail = "";
		if (player != null) {
			String selected = player.getPersistentData().getString(SELECTED_NODE);
			String key = LABEL_PREFIX + (selected.isEmpty() ? "empty" : selected);
			title = Component.translatable(key).getString();
			description = Component.translatable(key + ".desc").getString();
			quantity = Component.translatable(LABEL_PREFIX + "quantity_reserve").getString() + (int) getPlayerVariables().reserve_quantity;
			quality = Component.translatable(LABEL_PREFIX + "quality_reserve").getString() + (int) getPlayerVariables().reserve_quality;
			String detailKey = key + ".desc1";
			String translated = Component.translatable(detailKey).getString();
			if (!translated.equals(detailKey)) {
				detail = translated;
			}
		}
		graphics.drawString(font, title, 8, 178, -52, false);
		graphics.drawString(font, description, 9, 192, -1, false);
		graphics.drawString(font, quantity, 3, 3, -13158601, false);
		graphics.drawString(font, quality, 3, 14, -16777114, false);
		graphics.drawString(font, detail, 9, 202, -1, false);
	}

	@Override
	public boolean keyPressed(int key, int scanCode, int modifiers) {
		boolean handled;
		if (key == GLFW.GLFW_KEY_ESCAPE) {
			minecraft.player.closeContainer();
			handled = true;
		} else {
			handled = super.keyPressed(key, scanCode, modifiers);
		}
		return handled;
	}

	private record ButtonLayout(int id, String texture, int x, int y, int width, int height) {
	}

	private enum Branch {
		DEFENSE(3, "node_add_def", 71, 10, Node.DEFENSE),
		RESISTANCE(7, "node_add_resis", 71, 34, Node.RESISTANCE),
		SPEED(11, "node_add_speed", 71, 58, Node.SPEED),
		SANITY(15, "node_add_nervous", 71, 82, Node.SANITY),
		DAMAGE(20, "node_add_damage", 199, 10, Node.DAMAGE),
		LESS_DAMAGE(24, "node_less_damage", 199, 34, Node.LESS_DAMAGE),
		BARRIER(28, "node_living_barrier", 199, 58, Node.BARRIER),
		DODGE(32, "node_add_miss", 199, 82, Node.DODGE),
		REAL_DAMAGE(37, "node_real_damage", 55, 106, Node.REAL_DAMAGE),
		HEAL_DAMAGE(41, "node_heal_damage", 55, 130, Node.HEAL_DAMAGE),
		WORSE_BREAK(45, "node_worse_break", 55, 154, Node.WORSE_BREAK),
		EUNECTES(50, "talent_eunectes", 183, 119, Node.EUNECTES),
		LESS_ARMOR(54, "node_reduce_armor", 183, 143, Node.LESS_ARMOR);

		final int firstId;
		final String texture;
		final int x, y;
		final Node node;

		Branch(int firstId, String texture, int x, int y, Node node) {
			this.firstId = firstId;
			this.texture = texture;
			this.x = x;
			this.y = y;
			this.node = node;
		}
	}

	private enum Sprite {
		BACKGROUND("player_evo_bg", 304, 216),
		CHECK("player_evo_checked", 6, 6),
		RANK_BAR("player_evolution_ids", 72, 7),
		SHORT("player_evo_short_bar", 4, 1),
		QUAD("player_evo_quart_bar", 9, 74),
		QUAD_REVERSE("player_evo_quart_bar_reverse", 9, 74),
		TRIPLE("player_evo_triple_bar", 9, 50),
		TRIPLE_REVERSE("player_evo_triple_bar_reverse", 9, 50),
		DOUBLE("player_evo_double_bar", 9, 26),
		DOUBLE_REVERSE("player_evo_double_bar_reverse", 9, 26);

		final ResourceLocation texture;
		final int width, height;

		Sprite(String name, int width, int height) {
			texture = new ResourceLocation(CaerulaArborMod.MODID, "textures/screens/" + name + ".png");
			this.width = width;
			this.height = height;
		}

		void draw(GuiGraphics graphics, int x, int y) {
			graphics.blit(texture, x, y, 0, 0, width, height, width, height);
		}
	}
}
