# yoinc-bot

[![GitHub release](https://img.shields.io/github/v/release/yoinc-development/yoinc-bot)](https://github.com/yoinc-development/yoinc-bot)

## Description

This bot is designed and build for the YOINC discord server.

## FAQ
### Can I host my own version of this bot?

Yes. Currently, there are some properties that need to be set in the `config.properties`, however the goal would be to keep these properties to a low amount / reduce them over time.

As of now, you will need the following properties:
- `discord.key` = Your discord bot token
- `discord.secret` = The bot's own secret, sent to carthage as `X-Bot-Secret`. It must match the bot's `bots.secret` on the dashboard (it is not the client secret from the Discord developer portal)
- `bungie.key` = Your bungie api key
- All API endpoints:
  - `dekarios.api` (internal project)
  - `bungie.api`
  - `carthage.url` (internal project)

### Can I invite this instance to my server?

I would recommend against it.