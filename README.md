# BubbleVillagers

[![Supports Folia](https://img.shields.io/badge/Supports-Folia-blue)](https://papermc.io/software/folia)
[![Minecraft Version](https://img.shields.io/badge/Minecraft-26.1.2%2B-green)](https://www.minecraft.net/)
[![Java Version](https://img.shields.io/badge/Java-25-orange)](https://adoptium.net/)

**BubbleVillagers** (formerly VillagerOptimizer) is a powerful performance optimization plugin that helps combat heavy villager lag by allowing players and administrators to optimize their trading halls and villager setups.

## ✨ Features

### 🚀 Performance Optimization
- **AI Toggle System**: Remove AI from villagers to reduce server load while maintaining trading functionality
- **Smart Optimization**: Villagers can still restock trades and level up even when optimized
- **Configurable Cooldowns**: Prevent spam optimization with customizable cooldowns
- **Radius Commands**: Optimize or unoptimize multiple villagers at once in a specified radius

### 🎮 Multiple Optimization Methods
1. **Nametag Optimization**: Use nametags on villagers to optimize them
2. **Block Method**: Place specific blocks (configurable) next to a villager
3. **Workstation Method**: Place a villager's workstation to optimize it
4. **Command-Based**: Use commands to optimize villagers in bulk

### 🌍 Cross-Version Support
- **Minecraft 26.1.2 to 26.3**: Built against Paper 26.3, tested on the 26.1.2, 26.2 and 26.3 APIs
- **Folia Ready**: Fully compatible with Folia's regionized multithreading
- **Paper Optimized**: Built specifically for Paper and its forks

### 📊 Additional Features
- **Multi-Language Support**: English, German, Italian, Korean, Russian, Chinese
- **Adventure API**: Modern text formatting with MiniMessage support
- **bStats Integration**: Optional anonymous usage statistics
- **Trade Restocking**: Configurable automatic trade restocking
- **Permission System**: Granular permission control for all features

## 📋 Requirements

- **Minecraft Version**: 26.1.2 or newer
- **Server Software**: Paper, Folia, Purpur, or a compatible Paper fork
- **Java Version**: Java 25

## 🔧 Installation

1. Download the latest version from [Spigot](https://www.spigotmc.org/) or [Modrinth](https://modrinth.com/)
2. Place the `BubbleVillagers-X.X.X.jar` file in your server's `plugins` folder
3. Restart your server or use a plugin manager to load it
4. Configure the plugin in `plugins/BubbleVillagers/config.yml`
5. Reload with `/bubblevillagers reload` or restart the server

## 📝 Commands

| Command | Description | Permission | Aliases |
|---------|-------------|------------|---------|
| `/villageroptimizer [reload\|version\|disable\|glow\|clearglow]` | Admin commands | `bubblevillagers.admin` | `/vo`, `/bv`, `/bubblevillagers` |
| `/optimizevillagers <radius>` | Optimize villagers in radius | `bubblevillagers.optimize` | `/optvils`, `/noai`, `/bvopt` |
| `/unoptimizevillagers <radius>` | Unoptimize villagers in radius | `bubblevillagers.unoptimize` | `/unoptvils`, `/noaiundo`, `/bvunopt` |

### Command Examples
```
/optimizevillagers 50          # Optimize all villagers within 50 blocks
/unoptimizevillagers 30        # Restore AI to villagers within 30 blocks
/bubblevillagers reload        # Reload plugin configuration
/bubblevillagers version       # Check plugin version
```

## 🔐 Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `bubblevillagers.*` | Access to all features | op |
| `bubblevillagers.admin` | Admin commands (reload, version, disable, glow, clearglow) | op |
| `bubblevillagers.optimize` | Use optimization commands | op |
| `bubblevillagers.unoptimize` | Use unoptimization commands | op |

### Legacy Permissions
The plugin maintains backward compatibility with VillagerOptimizer permissions:
- `villageroptimizer.admin`
- `villageroptimizer.optimize`
- `villageroptimizer.unoptimize`

## ⚙️ Configuration

The plugin offers extensive configuration options:

```yaml
general:
  default-language: en_us            # en_us, de_de, it_it, ko_kr, ru_ru, zh_cn
  auto-language: true                # Use the language of the player's client

optimization-methods:
  commands:
    optimizevillagers:
      max-block-radius: 100
      cooldown-seconds: 600
  nametag-optimization:
    enable: true
    names: [Optimize, DisableAI]
  block-optimization:
    enable: false
    materials: [LAPIS_BLOCK, GLOWSTONE, IRON_BLOCK]
  workstation-optimization:
    enable: false

gameplay:
  restock-optimized-trades:
    restock-times: [1000, 13000]     # Time of day in ticks
```

See the generated `config.yml` for every option.

## 🌐 Supported Languages

- 🇺🇸 English (en_us)
- 🇩🇪 German (de_de)
- 🇮🇹 Italian (it_it)
- 🇰🇷 Korean (ko_kr)
- 🇷🇺 Russian (ru_ru)
- 🇨🇳 Chinese (zh_cn)

## 🔄 Migration from VillagerOptimizer

BubbleVillagers is fully backward compatible with VillagerOptimizer. Simply:
1. Stop your server
2. Remove the old VillagerOptimizer JAR
3. Add BubbleVillagers JAR
4. Start your server

All configurations and data will be automatically migrated.

## 🐛 Bug Reports & Feature Requests

Found a bug or have a feature request? Please open an issue on our [GitHub Issues](https://github.com/xGinko/VillagerOptimizer/issues) page.

## 📜 License

This project is licensed under the appropriate license - see the LICENSE file for details.

## 🙏 Credits

- **Original Author**: [xGinko](https://github.com/xGinko)
- **Maintainer**: Ξthan
- **Contributors**: See [GitHub Contributors](https://github.com/xGinko/VillagerOptimizer/graphs/contributors)

## 💖 Support

If you enjoy this plugin, please consider:
- ⭐ Starring the [GitHub repository](https://github.com/xGinko/VillagerOptimizer)
- 📝 Leaving a review on Spigot or Modrinth
- 💰 Supporting the developers

---

**Note**: This plugin is designed for performance optimization. Always test on a development server before deploying to production.
