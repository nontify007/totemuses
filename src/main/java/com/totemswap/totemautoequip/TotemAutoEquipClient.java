package com.totemswap.totemautoequip;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * ม็อด: เมื่อเปิดกระเป๋า (ปุ่ม E) ถ้ามือซ้าย (offhand) ไม่ใช่ Totem of Undying
 * ระบบจะหยิบ Totem จากกระเป๋ามาใส่ offhand ให้อัตโนมัติ (สลับของเดิมที่อยู่ offhand ออกไปแทน)
 *
 * เปิด/ปิดการทำงานได้ด้วยปุ่ม Right Shift (ปรับได้ในเมนู Controls ของเกม)
 */
public class TotemAutoEquipClient implements ClientModInitializer {

    // สถานะเปิด/ปิด (ค่าเริ่มต้น = เปิด)
    public static boolean enabled = true;

    // ช่วง slot id ของ PlayerScreenHandler ที่นับเป็น "กระเป๋าหลัก/hotbar"
    // 0-4 = crafting, 5-8 = armor, 9-35 = main inventory, 36-44 = hotbar, 45 = offhand
    private static final int INVENTORY_SLOT_START = 9;
    private static final int INVENTORY_SLOT_END = 44; // รวม hotbar
    private static final int OFFHAND_BUTTON = 40; // ใช้กับ SlotActionType.SWAP เพื่อสลับไป offhand

    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {

        // สร้างปุ่มลัดสำหรับเปิด/ปิดฟีเจอร์ (ค่าเริ่มต้น: Right Shift)
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.totemautoequip.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.totemautoequip.general"
        ));

        // เช็คทุก tick ว่ามีการกดปุ่มลัดหรือยัง
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    Text msg = enabled
                            ? Text.literal("§a[TotemAutoEquip] เปิดใช้งานแล้ว")
                            : Text.literal("§c[TotemAutoEquip] ปิดใช้งานแล้ว");
                    client.player.sendMessage(msg, true); // true = แสดงเหนือ hotbar (action bar)
                }
            }
        });

        // ทุกครั้งที่มีการเปิดหน้าจอ (screen) ใด ๆ ให้เช็คว่าเป็นหน้ากระเป๋า (E) หรือไม่
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!enabled) return;
            if (screen instanceof InventoryScreen) {
                tryEquipTotem(client);
            }
        });
    }

    /**
     * ค้นหา Totem of Undying ในกระเป๋า/hotbar แล้วสลับไปใส่ offhand
     * ถ้า offhand มี Totem อยู่แล้วจะไม่ทำอะไร
     */
    private static void tryEquipTotem(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) return;

        ItemStack offhandStack = player.getOffHandStack();
        if (offhandStack.isOf(Items.TOTEM_OF_UNDYING)) {
            return; // มี totem อยู่แล้ว ไม่ต้องทำอะไร
        }

        ScreenHandler handler = player.currentScreenHandler;
        if (handler == null) return;

        for (Slot slot : handler.slots) {
            int slotId = slot.id;
            if (slotId < INVENTORY_SLOT_START || slotId > INVENTORY_SLOT_END) {
                continue; // ข้าม crafting / armor / offhand slot เอง
            }
            if (slot.getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                // คลิก slot นี้แบบ SWAP กับปุ่ม 40 = สลับไปที่ offhand
                // (เหมือนเวลาผู้เล่นชี้ item แล้วกดปุ่ม "Swap Offhand" ในเกมจริง)
                client.interactionManager.clickSlot(
                        handler.syncId,
                        slotId,
                        OFFHAND_BUTTON,
                        SlotActionType.SWAP,
                        player
                );
                break; // เจอและสลับแล้ว หยุดค้นหาต่อ
            }
        }
    }
}
