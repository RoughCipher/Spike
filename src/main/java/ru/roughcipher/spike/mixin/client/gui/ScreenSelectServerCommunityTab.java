package ru.roughcipher.spike.mixin.client.gui;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.paged.Page;
import net.minecraft.client.gui.paged.PageRegistry;
import net.minecraft.client.gui.server.ScreenSelectServer;
import net.minecraft.client.gui.server.ServerEntry;
import net.minecraft.client.gui.server.ServerEntryComponent;
import net.minecraft.client.gui.server.ServerManager;
import net.minecraft.core.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.roughcipher.spike.client.server.CommunityServers;

import java.util.List;

@Mixin(ScreenSelectServer.class)
public abstract class ScreenSelectServerCommunityTab {

	@Shadow
	@Final
	public static PageRegistry CREATE_WORLD_PAGES;

	@Shadow
	@Final
	public ServerManager serverManager;

	@Shadow
	public ButtonElement buttonEdit;
	@Shadow
	public ButtonElement buttonDelete;
	@Shadow
	public ButtonElement buttonAddServer;

	@Unique
	private static Page spike$PAGE_COMMUNITY;

	@Unique
	private boolean spike$onCommunityPage = false;

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void spike$registerCommunityPage(CallbackInfo ci) {
		spike$PAGE_COMMUNITY = CREATE_WORLD_PAGES.register(
			new Page("gui.select_server.page.community.title", Items.TOOL_COMPASS.getDefaultStack())
		);
	}

	@Inject(method = "onPageChanged", at = @At("HEAD"))
	private void spike$onPageChanged(Page lastPage, Page newPage, CallbackInfo ci) {
		this.spike$onCommunityPage = (newPage == spike$PAGE_COMMUNITY);
	}

	@Inject(method = "refreshPages", at = @At("TAIL"))
	private void spike$refreshCommunityPage(CallbackInfo ci) {
		if (spike$PAGE_COMMUNITY == null) {
			return;
		}
		spike$PAGE_COMMUNITY.clearComponents();

		List<ServerEntry> servers = CommunityServers.getEntries(this.serverManager);
		for (ServerEntry entry : servers) {
			spike$PAGE_COMMUNITY.withComponent(new ServerEntryComponent((ScreenSelectServer) (Object) this, entry));
		}
	}

	 // disable edit/delete/add buttons on community tab
	@Inject(method = "setupButtons", at = @At("TAIL"))
	private void spike$hideEditButtonsOnCommunity(CallbackInfo ci) {
		if (this.spike$onCommunityPage) {
			if (this.buttonEdit != null) {
				this.buttonEdit.visible = false;
				this.buttonEdit.enabled = false;
			}
			if (this.buttonDelete != null) {
				this.buttonDelete.visible = false;
				this.buttonDelete.enabled = false;
			}
			if (this.buttonAddServer != null) {
				this.buttonAddServer.visible = false;
				this.buttonAddServer.enabled = false;
			}
		}
	}

	// keep edit/delete/add disabled on community tab
	@Inject(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/paged/ScreenPaged;render(IIF)V"
		)
	)
	private void spike$disableButtonsOnCommunityRender(int mx, int my, float renderPartialTicks, CallbackInfo ci) {
		if (this.spike$onCommunityPage) {
			if (this.buttonEdit != null) {
				this.buttonEdit.enabled = false;
				this.buttonEdit.visible = false;
			}
			if (this.buttonDelete != null) {
				this.buttonDelete.enabled = false;
				this.buttonDelete.visible = false;
			}
			if (this.buttonAddServer != null) {
				this.buttonAddServer.enabled = false;
				this.buttonAddServer.visible = false;
			}
		}
	}
}
