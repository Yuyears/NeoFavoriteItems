package mycraft.yuyears.neofavoriteitems.client;

import mycraft.yuyears.neofavoriteitems.legacy.Policy;

final class ConfigHelp {
   static String action(Policy.Action var0) {
      switch (var0) {
         case LEFT:
            return "允许用左键拿起整组、放入或交换物品。同类补入由「手动同类叠加」单独控制。";
         case RIGHT:
            return "允许用右键取走半组或放入一个物品。同类补入由「手动同类叠加」单独控制。";
         case DOUBLE:
            return "双击收集同类物品时，是否也从这个锁定格取走物品。";
         case DRAG:
            return "按住鼠标划过多个格子分配物品时，是否允许操作锁定格。";
         case SHIFT:
            return "允许 Shift 点击快速转移锁定格的物品。向锁定格转入还需物品可堆叠或符合空格规则。";
         case SWAP:
            return "允许在背包界面用数字键交换锁定格和快捷栏的物品。";
         case OFF:
            return "允许使用交换副手键互换主副手。任一手所在格禁止时都会拦截。";
         case DROP:
            return "允许按丢弃键从锁定格丢出一件物品。整组丢弃另设。";
         case THROW:
            return "允许按 Ctrl 加丢弃键丢出锁定格内的整组物品。";
         case STACK:
            return "默认禁止。鼠标拿着同类物品时，左键整组和右键单个都不能补入锁格。允许后仅放行可堆叠的补入。地面拾取独立设置。";
         case PICK:
            return "默认允许。禁止后，捡起的物品会跳过此格，放入其他可用格。标准背包自动插入也遵守此项，不受手动同类叠加影响。";
         case SORT:
            return "允许支持的整理功能移动该格物品。禁止时跳过此格，其他格照常整理。";
         case REFILL:
            return "允许适配的自动补货功能从此格取物或向此格补货。";
         case EXTRACT:
            return "允许自动化通过 Forge 或 AE 玩家背包接口取走锁定物品。仅增强档生效。";
         case CRAFT:
            return "允许原版配方书、JEI / HEI 标准填充和兼容的 AE2S 转移从此格取材。仅客户端安装时，服务器可能重新选格。";
         case PLACE:
            return "允许把锁定格内的方块放到世界中。放置会消耗方块。";
         case FOOD:
            return "允许吃掉食物或喝下饮品。喝完会留下容器的饮品还需允许容器转换。";
         case USE:
            return "允许右键使用工具等物品。放置方块、进食和饮用单独控制。";
         case ATTACK:
            return "允许用主手锁定的物品攻击实体。";
         case BREAK:
            return "允许手持锁定物品左键挖掘方块。";
         case CONVERT:
            return "允许使用桶或饮用后改变手中容器。还需允许对应的右键使用或饮用。";
         case MEMORY:
            return "耗尽后保留物品特征，只接受匹配的补入物。需关闭自动解锁空槽位，匹配精度由全局规则决定。";
         case BYPASS:
            return "允许按旁路键临时解除保护。";
         default:
            throw new AssertionError(var0);
      }
   }

   static String setting(String var0) {
      switch (var0) {
         case "防护强度":
            return "兼容档保护基础交互和拾取。增强档增加自动抽取保护。";
         case "临时绕过策略":
            return "普通绕过按住旁路键即生效。防误触需连续按住指定时间。强制死锁禁用旁路键。";
         case "长按时间":
            return "仅用于防误触长按。按住旁路键达到此时长才能临时绕过，松开即恢复。";
         case "物品记忆精度":
            return "严格检查物品、元数据和 NBT。普通忽略 NBT。宽松只检查物品 ID。换档后空格的旧记忆会清除。";
         case "收藏状态移动方式":
            return "默认固定在槽位。跟随物品时，允许的整组点击、数字键换位和背包内快速移动会携带收藏与单槽设置。拆分时保留原标记。";
         case "数据保存":
            return "双端持久化会在服务端也保存玩家锁定数据。仅客户端保存时，重连后由客户端提供记录。";
         case "死亡保护":
            return "遵循游戏规则按原版处理。保留锁定状态只保留格子标记。保留锁定物品还会保护对应物品。";
         case "手提包内部锁定":
            return "启用 Ender Utilities 手提包内部槽位和存储卡锁定。锁卡只保护卡本身，不锁卡内物品。";
         case "异常自动报告":
            return "发生异常时写入诊断报告。关闭后仍能手动导出。报告和最近事件各保留最新 32 条。";
         case "详细拦截日志":
            return "开启后将常规拦截写入游戏日志。关闭后仍可在此页查看最近事件，异常照常记录。";
         case "同步状态":
            return "仅客户端安装时无法控制服务器的拾取和自动化。联机请在两端安装相同版本。";
         case "单槽设置":
            return "打开背包，鼠标不要拿物品。按住收藏键，右键已锁定的玩家槽位即可单独配置。";
         case "auto_unlock_empty":
            return "物品耗尽时自动解除锁定。需要保留空格或启用物品记忆时请关闭。";
         case "lock_empty":
            return "允许直接收藏空格。开启自动解锁空槽位时不可用。";
         case "allow_into_locked_empty":
            return "允许向锁定空格放入物品。有物品记忆时按记忆匹配。";
         case "prevent_click":
            return "限制对锁定格的普通点击和双击收集。叠加规则允许的补入仍可执行。";
         case "prevent_drop":
            return "限制丢弃锁定物品，包括单个和整组丢弃。";
         case "prevent_quick_move":
            return "限制快速移动锁定物品。支持逐格过滤的批量操作可继续处理其他格。";
         case "prevent_shift_click":
            return "限制按住 Shift 点击时将锁定物品转移到另一侧。";
         case "prevent_drag":
            return "限制鼠标拖动分配物品时写入锁定格。";
         case "lock_split_stacks":
            return "跟随物品时，拆分出的物品也继承锁定和该槽位的规则。关闭时只有原堆保留锁定。";
         case "prevent_swap":
            return "限制数字键换位和主副手交换锁定物品。";
         case "allow_bypass":
            return "允许玩家按旁路键临时绕过保护。关闭后个人设置不能放宽此限制。";
         case "material_mode_label":
            return "选择此图层是否绘制材质。";
         case "opacity_behavior_label":
            return "旁路标记可直接使用设定的不透明度，也可与正常锁定时的不透明度相乘。";
         case "opacity_label":
            return "调整标记的不透明度。数值越低越透明。";
         case "anchor_label":
            return "选择标记相对槽位的对齐位置。偏移量以此为起点。";
         case "offset":
            return "横向和纵向微调位置。正值向右或向下。";
         case "render_size":
            return "调整此图层绘制的宽和高。";
         case "scale":
            return "按比例缩放当前图层。";
         case "rotation":
            return "调整标记旋转角度，单位为度。";
         case "z_index":
            return "设置图层的绘制顺序，数值较大的图层靠前。";
         case "overflow":
            return "允许标记超出槽位边缘。开启裁剪时超出部分仍会隐藏。";
         case "clip":
            return "只绘制槽位范围内的部分，避免标记遮住旁边格子。";
         case "logic.visual_feedback":
            return "锁定或解锁时显示操作反馈。";
         case "logic.sound_feedback":
            return "锁定或解锁时播放提示音。";
         case "logic.sound_id":
            return "选择锁定、解锁和拦截提示使用的声音，可搜索声音 ID。";
         case "logic.volume":
            return "调整操作提示音的响度。";
         case "logic.pitch":
            return "调整操作提示音的音调。";
         case "nfi14.hud":
            return "在游戏下方的快捷栏显示锁定标记。";
         case "nfi14.bogo":
            return "仅单人。开启后会额外显示 Bogo 锁，临时绕行时暂停同步的锁。手动添加的 Bogo 锁仍生效。关闭也保留 NFI 整理保护。";
         default:
            return null;
      }
   }
}
