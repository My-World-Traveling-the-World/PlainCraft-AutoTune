package local.plaincraftautotune.mixin;

import local.plaincraftautotune.PlainCraftAutoTuneModMenu;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在「创建世界」的画面里加一个「自动调优配置」按钮。
 *
 * <p>目标 {@code CreateWorldScreen$GameTab} 是包私有类，所以用字符串 target 而不是类字面量，
 * 避免编译期可见性问题；注入点用 {@code require = 0}，目标方法签名变化时安静跳过而不是崩溃。
 *
 * <p><b>2026-11-05 重写说明</b>：这个文件原先是 CFR 0.152 的反编译产物，import 写的是官方名
 * （{@code net.minecraft.client.Minecraft}），方法调用却是 intermediary 名
 * （{@code Button.method_46430}、{@code SharedConstants.method_16673}、{@code this.field_42139}），
 * 两种命名体系混在同一个文件里，一行都编译不过。现在按 1.21.1 mojmap 全量改写：
 * <ul>
 *   <li>{@code Button.method_46430(c, onPress).method_46432(210).method_46431()}
 *       → {@code Button.builder(c, onPress).width(210).build()}</li>
 *   <li>{@code SharedConstants.method_16673().method_48022()}
 *       → {@code SharedConstants.getCurrentVersion().isStable()}</li>
 *   <li>{@code this.field_42139.method_46455(e, r, c, s)}
 *       → {@code this.layout.addChild(e, r, c)}（GridLayout 有 3 参重载，不必自己取 LayoutSettings）</li>
 *   <li>{@code Minecraft.method_1551()} / {@code field_1755} / {@code method_1507}
 *       → {@code getInstance()} / {@code screen} / {@code setScreen()}</li>
 * </ul>
 * 行号语义（原 {@code isSnapshot ? 5 : 6}）保持不变：只是给按钮找一行不撞已有控件的格子。
 */
@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
public abstract class CreateWorldGameTabMixin extends GridLayoutTab {
    protected CreateWorldGameTabMixin(Component component) {
        super(component);
    }

    @Inject(method = {"<init>"}, at = {@At(value = "TAIL")}, require = 0)
    private void plaincraft$addAutoTuneButton(CallbackInfo callbackInfo) {
        Button button = Button.builder(
                        Component.literal("\u81ea\u52a8\u8c03\u4f18\u914d\u7f6e"),
                        clicked -> plaincraft$openAutoTuneConfigScreen())
                .width(210)
                .build();
        int row = SharedConstants.getCurrentVersion().isStable() ? 5 : 6;
        this.layout.addChild(button, row, 0);
    }

    private static void plaincraft$openAutoTuneConfigScreen() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        Screen screen = minecraft.screen;
        if (screen != null) {
            minecraft.setScreen(PlainCraftAutoTuneModMenu.createConfigScreen(screen));
        }
    }
}
