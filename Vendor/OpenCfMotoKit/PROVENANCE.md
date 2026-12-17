# OpenCfMoto protocol engine

Source: Kevinparra535/opencfmoto-ios, Git tree 43d063e29fa8df249174722e31d6a5831df8c1a5.
License: AGPL-3.0-or-later; original SPDX identifiers, LICENSE, NOTICE and CREDITS retained.

This Swift package supplies the 552X EasyConn legacy output.
App/EasyConnLegacyBridge.swift selects the legacy profile only for explicitly selected 552X legacy presets.
Existing vehicle presets continue to use the native engine. The sources compiled by the host are
retained without modification. Navigation, trips, dashboard UI, camera and settings implementations
previously excluded from the target are omitted, along with tests and navigation fixtures not selected
by this package. The selected link, networking, clock and client-info tests and their helpers remain.
LICENSE, NOTICE, CREDITS and SPDX identifiers are preserved. The package supports iOS 15/macOS 13;
the host application's deployment target is unchanged.
