package com.example.carwithin;

/** Name families suggest a protocol; the P2P controller still verifies the full selected identity. */
public final class DeviceCatalog {
    private DeviceCatalog() {}
    public static boolean yadeaCandidate(String name) {
        if (name == null) return false;
        String normalized = name.trim().toUpperCase(java.util.Locale.ROOT);
        if (normalized.matches("(?:DIRECT-[A-Z0-9]{2}[-_ ]?)?(?:AP[-_ ]*)?(?:YD|YADEA|雅迪)(?:[-_ ][A-Z0-9_-]+|[A-Z0-9]*)")) return true;
        if (normalized.matches("(?:DIRECT-[A-Z0-9]{2}[-_ ]?)?YD[A-Z0-9_-]{4,}")) return true;
        if (normalized.contains("YADEA") || normalized.contains("雅迪")) return true;
        // Some clusters put the AP marker after their YD model prefix or include both tokens
        // in a vendor name. Match bounded AP/YD markers in either order without matching words
        // such as "Holiday" merely because they contain the letters YD.
        String[] tokens = normalized.split("[^A-Z0-9]+");
        boolean hasAccessPoint = java.util.Arrays.asList(tokens).contains("AP");
        boolean hasYadea = java.util.Arrays.asList(tokens).contains("YD");
        return hasAccessPoint && hasYadea;
    }
    static boolean matchesYadeaNetwork(String name, String bssid, String savedName, String savedBssid) {
        if (!yadeaCandidate(name) || bssid == null || bssid.equals("02:00:00:00:00:00") ||
            !bssid.matches("(?i)(?:[0-9a-f]{2}:){5}[0-9a-f]{2}")) return false;
        return savedName == null || savedName.equals(name) && bssid.equalsIgnoreCase(savedBssid);
    }
    public static boolean ninebotCandidate(String name) {
        return name!=null && name.matches("DIRECT-9c4h[A-Za-z0-9]{4,16}");
    }
    public static boolean ninebotFiveCandidate(String name) {
        return ninebotCandidate(name) ||
                (name != null && name.matches("(?i)(?:(?:DIRECT-)?c7[A-Za-z0-9]+|DIRECT-082g[A-Za-z0-9]{8})"));
    }
    public static boolean zeehoCandidate(String name) {
        return name!=null && name.matches("ZEEHO-[A-Fa-f0-9]{6}");
    }
    /**
     * 钱江赛 550ES 仪表热点名形如 qj_moto_P2P_4410（后缀随机），与极核 ZEEHO- 前缀不同。
     * 仅用于把该热点归入 550ES 专用实验档位，不影响赛 450 等仍走 ZEEHO- 前缀的档位。
     */
    public static boolean qjMotoCandidate(String name) {
        return name!=null && name.matches("(?i)qj_moto_p2p_[A-Za-z0-9]+");
    }
    /** 赛 550ES 实验档：ZEEHO- 原厂热点或 qj_moto_P2P_* 热点。 */
    public static boolean qj550EsCandidate(String name) {
        return zeehoCandidate(name) || qjMotoCandidate(name);
    }
    static boolean matchesZeehoHuName(String selectedName, String huName) {
        // The selected group's owner is already verified by P2pController.
        if (!zeehoCandidate(selectedName) || huName == null) return false;
        return selectedName.equals(huName) || huName.matches("CFDL[0-9]{2}-[A-Fa-f0-9]{4}");
    }
    /**
     * 赛 550ES 专用 0x10010 名称校验（仅在当前选中 550ES 档位时调用，与热点名解耦）。
     * 该仪表上报的 HUName 是供应商代号（实测 GZLH03-DC0D），既不是 ZEEHO- 也不是 CFDL 前缀，
     * 因此不能复用极核原厂规则。P2P 组所有者已由 P2pController 核对（MAC/IP），这里只要求
     * HUName 非空，并接受已知的钱江/供应商代号前缀或与所选热点同名，避免对任意字符串放行。
     * 注意：本方法只做匹配，不打印 HUID 等身份字段。
     */
    static boolean matchesQj550EsHuName(String selectedName, String huName) {
        if (!qj550EsCandidate(selectedName) || huName == null) return false;
        String name = huName.trim();
        return name.matches("(?i)GZLH[0-9]{2}-[A-Fa-f0-9]{4}")
                || selectedName.equalsIgnoreCase(name);
    }

    public static boolean shouquCandidate(String name) {
        return name != null && name.matches("(?i)(?:DIRECT-)?WJMT_.+");
    }
    public static boolean tailingCandidate(String name) {
        return name!=null && name.matches("TL-DASH-[A-Fa-f0-9]{6}");
    }
}
