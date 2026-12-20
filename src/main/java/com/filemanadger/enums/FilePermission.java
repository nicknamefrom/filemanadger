package com.filemanadger.enums;

public enum FilePermission {
    READ(1),
    WRITE(2),
    DELETE(4),
    SHARE(8);

    public static final int OWNER_MASK = mask(READ, WRITE, DELETE, SHARE);

    private final int bit;

    FilePermission(int bit) {
        this.bit = bit;
    }

    public int bit() {
        return bit;
    }

    public static int mask(FilePermission... permissions) {
        int mask = 0;
        for (FilePermission p : permissions) {
            mask |= p.bit();
        }
        return mask;
    }

    public static boolean has(int mask, FilePermission permission) {
        return (mask & permission.bit()) != 0;
    }

    public static int fromNames(String... names) {
        int mask = 0;
        for (String name : names) {
            mask |= FilePermission.valueOf(name.trim().toUpperCase()).bit();
        }
        return mask;
    }

    public static String toNames(int mask) {
        if (mask == 0) {
            return "—";
        }
        StringBuilder sb = new StringBuilder();
        for (FilePermission p : values()) {
            if (has(mask, p)) {
                if (!sb.isEmpty()) {
                    sb.append(',');
                }
                sb.append(p.name());
            }
        }
        return sb.toString();
    }
}
