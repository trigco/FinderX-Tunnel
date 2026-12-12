# FinderX Tunnel

**Current release: FinderX Tunnel 1.3.1**

Superfast DNS tunnel VPN for Android with multiplexing support.
Bring your own server: VLESS over DNSTT / Slipstream, TCP/QUIC (XHTTP/xudp),
SSH and more. Material 3 Expressive UI in the FinderX design
language - HCT seed palette, tonal surfaces, sheet navigation.

## Features
- Slipstream (QUIC multipath, multi-resolver) + DNSTT, VLESS-TCP, XHTTP/QUIC, SSH transports
- Multiplexing: parallel workers + multi-resolver bonding
- Speed boost tuning, resolver scanner, MTU tools
- Profile import/export, locked connect-only sharing
- In-app updater via GitHub Releases (latest.json)
- Signed arm64-v8a and armeabi-v7a APKs

## Changelog
- **1.3.1** - DNS fix: TUN DNS (port 53) routed to Xray built-in DNS
  outbound with DoH upstream through the tunnel (UDP cannot ride
  VLESS-TCP/Slipstream); IPv6 TUN address + default route so apps
  cannot bypass the tunnel over IPv6.
- **1.3.0** - Slipstream engine: bundled slipstream-client, multi-resolver
  (comma separated, e.g. 8.8.8.8,8.8.4.4 + local resolvers), VLESS chain
  over Slipstream like DNSTT. Arm64 only (no upstream arm32 client).
- **1.2.0** - Separate SSH/Xray editor sections, premium update sheet
  and logs (device info heading), spring page transitions, hotspot
  proxy share toggle.
- **1.1.3** - SSH redirect fix (101 then 301/302 responses consumed
  correctly); update sheet wired with the current versionCode.
- **1.1.2** - In-app update bottom sheet on launch when a newer
  release exists; BouncyCastle/sshj ProGuard keep rules.
- **1.1.1** - Settings "Check for updates" button.
- **1.1.0** - Logo, real traffic speed, live notification, tonal background/status area.
- **1.0.0** - First release: FinderX M3 Expressive UI, HCT colour,
  multiplexing settings, signing key, updater, CI releases.
