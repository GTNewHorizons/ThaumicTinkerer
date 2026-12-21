package thaumic.tinkerer.common.core.handler.kami;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import thaumic.tinkerer.common.item.kami.tool.ItemIchorPickAdv;

/**
 * Created by Katrina on 31/03/14.
 */
public class KamiDimensionHandler {

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        if (event.isCanceled() || event.world.isRemote) return;
        if (event.action == PlayerInteractEvent.Action.LEFT_CLICK_BLOCK) {
            ItemStack stack = event.entityPlayer.getCurrentEquippedItem();
            if (event.world.getBlock(event.x, event.y, event.z) == Blocks.bedrock) {
                if (stack != null && stack.getItem() instanceof ItemIchorPickAdv pick) {
                    pick.onBedrockLeftClick(stack, event.x, event.y, event.z, event.face, event.entityPlayer);
                }
            }
        }
    }
}
