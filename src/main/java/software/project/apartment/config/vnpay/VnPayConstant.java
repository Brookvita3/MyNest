package software.project.apartment.config.vnpay;

public final class VnPayConstant {
    private VnPayConstant() {
        throw new UnsupportedOperationException("This is a constants class and cannot be instantiated");
    }

    public static final String VERSION = "2.1.0";
    public static final String COMMAND = "pay";
    public static final String ORDER_TYPE = "other";
    public static final String CURR_CODE = "VND";
    public static final String LOCALE = "vn";
}
