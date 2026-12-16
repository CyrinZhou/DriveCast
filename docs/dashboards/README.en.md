# DriveCast instrument connection guide

[Documentation](../README.md) · [All brands and profiles](../COMPATIBILITY-REFERENCE.en.md) · [User guide](../USER-GUIDE.en.md) · [中文](README.md)

This guide describes connection entries in the current DriveCast Android app. Select the exact brand/profile under Settings → Connection → Instrument & receiver, then save the default content. Different instruments from the same brand can use different protocols.

There are **16 brands and 63 instrument profiles**. The [catalog](../COMPATIBILITY-REFERENCE.en.md) lists every Android menu profile, default output and experimental status. Vehicle feedback describes DriveCast sessions only.

## Before connecting

Enable Wi-Fi and system location; grant the requested location, nearby Wi-Fi or Bluetooth permissions. End other active projection sessions and open the instrument's connectivity page. Car-connectivity content requires a compatible installed host such as Car+, CarWith, Jovi InCar or standalone CarLife+. Other sources work without a host.

<a id="p2p-network"></a>

## Wi-Fi Direct instruments

Ninebot, TAILG and some ZEEHO, CFMOTO and motorcycle profiles use Wi-Fi Direct. Scan in connection settings, select the matching instrument and confirm Android's prompt. Once its network is ready, connect from Home to start the saved content.

If filtering hides the instrument, temporarily enable Show All P2P Devices and verify its name and MAC before selecting. Saved targets can be used on subsequent connection attempts. Ninebot 4.3/5/7-inch profiles also offer vehicle Bluetooth pairing and navigation wake; Bluetooth, Wi-Fi and projected video remain separate stages.

<a id="ap-network"></a>

## Instrument AP hotspots

Some Shouqu, CFMOTO, Honda, Cyclone, KOVE, ZXMOTO, Zontes and Moto Morini profiles expose Use Current Wi-Fi AP. The selected profile determines whether that entry is available.

Join the instrument hotspot on the phone, select the exact profile and use the AP connection entry. Return Home to start projection. The instrument QR dialog can parse supported codes from images or pasted text; verify the resulting network details.

ZXMOTO 500RR 2025/2026 expects the joined hotspot gateway to match the profile, defaulting to `192.168.13.1` / `192.168.21.1` respectively.

**Yadea has a dedicated AP discovery flow:** Home → Connect scans, offers first-time AP selection inside DriveCast and then asks for Android's network confirmation. Subsequent attempts prefer the saved SSID/BSSID. See the [Yadea guide](../yadea-projection.en.md).

<a id="bluetooth-network"></a>

## Bluetooth network setup

Selected KOVE EasyConn and ThinkerRide profiles establish an instrument Bluetooth session before Wi-Fi. Select the correct profile and the instrument Bluetooth device, complete system prompts and wait for networking.

The EasyConn 450RR Isle of Man I / 450R 2024 profiles differ from the ThinkerRide 450R / 450 Rally / 800X profiles. A Bluetooth connection alone does not confirm that the projection network is ready.

<a id="phone-hotspot"></a>

## Instrument joins the phone hotspot

The Cyclone RC401 6.75-inch profile uses the phone hotspot. Enable it and let the instrument join, then enter the **instrument's IPv4 address** from the hotspot client list. Use the phone-hotspot connection entry. The address must belong to that subnet; do not enter the phone's own address.

<a id="browser-output"></a>

## LAN browser

LAN Browser is an additional output option. Connect the receiver and phone to a network that permits communication, start the source and open the actual address shown on Home. Enable sound on the receiver page when needed.

## Display, audio and troubleshooting

Default profile dimensions are initial protocol settings; negotiated dimensions take priority when supported. Select the right profile and adjust rotation or mirroring under Projection Content for non-CarLife sources. CarLife's requested frame rate cannot override transport limits. Sound normally uses the phone, headset or helmet.

Use the [FAQ](../FAQ.en.md) to identify the failing stage: discovery, network join, handshake or first video frame. Reports should include DriveCast version, phone/Android, instrument model/year/firmware and profile. See the [support template](../SUPPORT.en.md).
