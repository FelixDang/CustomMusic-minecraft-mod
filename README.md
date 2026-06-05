# CustomMusic Mod

一个适用于 **Minecraft 1.21.1 NeoForge** 的音乐替换模组，可以用你自己的音乐文件替换原版背景音乐。

## 功能

- 🔇 **完全替换原版背景音乐**：主菜单、生存模式、创造模式、水下、末地、鸣谢等场景的音乐均可替换
- 📁 **简单易用**：只需将 `.ogg` 音乐文件放入 `config/custommusic/` 对应目录即可
- 🎲 **随机播放**：同一分类下的多首曲目会随机切换
- ⚙️ **可配置**：支持开关模组、随机/顺序播放、音量调节等
- 🛡️ **安全回退**：若未放入任何音乐文件，自动使用原版音乐

## 安装

1. 确保已安装 **NeoForge 1.21.1**
2. 将 `custommusic-1.0.0.jar` 放入 `.minecraft/mods/` 目录
3. 启动游戏

## 使用方法

### 1. 准备音乐文件

将你想要使用的音乐转换为 `.ogg` 格式（推荐使用 [Audacity](https://www.audacityteam.org/)、[ffmpeg](https://ffmpeg.org/) 或在线转换工具）。

> **ffmpeg 转换示例：**
> ```bash
> ffmpeg -i your_song.mp3 -c:a libvorbis -b:a 128k output.ogg
> ```

### 2. 放入音乐文件

将 `.ogg` 文件放入 `config/custommusic/` 对应的子目录下：

```
config/custommusic/
├── README.txt          ← 自动生成的说明文件
├── menu/               ← 主菜单音乐
│   ├── menu_1.ogg      ← 必须按此命名（menu_1 ~ menu_3）
│   ├── menu_2.ogg
│   └── menu_3.ogg
├── creative/           ← 创造模式音乐
│   ├── creative_1.ogg
│   ├── creative_2.ogg
│   └── creative_3.ogg
├── game/               ← 生存/一般游戏音乐
│   ├── game_1.ogg
│   ├── game_2.ogg
│   ├── game_3.ogg
│   └── game_4.ogg
├── underwater/         ← 水下音乐
│   ├── underwater_1.ogg
│   └── underwater_2.ogg
├── end/                ← 末地音乐
│   └── end_1.ogg
└── credits/            ← 鸣谢/终末之诗音乐
    └── credits_1.ogg
```

> **重要：** 文件名必须与以上命名规则一致（如 `menu_1.ogg`、`game_2.ogg`），这样模组才能正确识别。

### 3. 享受自定义音乐！

启动游戏后，模组会自动读取你的音乐文件。进入相应场景后，原版背景音乐将被你的自定义音乐替代。

## 配置文件

配置文件位于 `config/custommusic.toml`（首次启动后自动生成）：

```toml
# 是否启用模组（设为 false 恢复原版音乐）
enabled = true

# 是否随机播放（true=随机, false=顺序）
shuffle = true

# 自定义音乐音量（0.0 ~ 1.0）
custom_volume = 1.0

# 两首音乐之间的最小间隔（秒）
min_delay_seconds = 20
```

## 场景对应关系

| 场景分类 | 目录 | SoundEvent ID | 原版音乐 |
|---------|------|--------------|---------|
| 主菜单 | `menu/` | `minecraft:music.menu` | 主菜单背景音乐 |
| 创造模式 | `creative/` | `minecraft:music.creative` | 创造模式背景音乐 |
| 游戏内 | `game/` | `minecraft:music.game` | 生存/冒险模式音乐 |
| 水下 | `underwater/` | `minecraft:music.under_water` | 水下环境音乐 |
| 末地 | `end/` | `minecraft:music.end` | 末地维度音乐 |
| 鸣谢 | `credits/` | `minecraft:music.credits` | 击杀末影龙后鸣谢音乐 |

## 构建说明

如果你想从源码构建此模组：

1. 克隆/下载本项目
2. 运行 `./gradlew build`
3. 构建产物位于 `build/libs/custommusic-1.0.0.jar`

## 常见问题

**Q: 为什么我的音乐没有播放？**
A: 请检查：
- 文件是否为 `.ogg` 格式（不是 `.mp3`）
- 文件名是否正确（如 `menu_1.ogg`、`game_2.ogg`）
- 文件是否放入了正确的子目录

**Q: 如何将 MP3 转换为 OGG？**
A: 推荐使用 ffmpeg：
```bash
ffmpeg -i "你的歌曲.mp3" -c:a libvorbis -b:a 128k "输出文件.ogg"
```
或使用 Audacity（免费开源音频编辑器）：文件 → 导出 → 导出为 OGG。

**Q: 可以放更多音乐文件吗？**
A: 目前每个分类支持的曲目数量是固定的（如 menu 最多 3 首，game 最多 4 首）。如果需要更多，可以修改源码中的 `ModSoundEvents.java` 增加更多 SoundEvent。

**Q: 可以在服务器中使用吗？**
A: 此模组是纯客户端模组，不需要安装在服务器上。每个玩家可以独立使用自己选择的音乐。

## 技术细节

- 使用 NeoForge 的 `SelectMusicEvent` API 拦截原版音乐选择
- 通过虚拟资源包（`PackResources`）动态加载 `config/custommusic/` 下的用户文件
- SoundEvent 注册使用 `DeferredRegister` 系统
- 配置文件使用 NeoForge `ModConfigSpec`

## 许可证

MIT License
