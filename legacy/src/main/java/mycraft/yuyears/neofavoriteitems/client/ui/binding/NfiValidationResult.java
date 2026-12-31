package mycraft.yuyears.neofavoriteitems.client.ui.binding;
import mycraft.yuyears.neofavoriteitems.Compat;


public final class NfiValidationResult {
    private final boolean valid;
    private final String message;
    public NfiValidationResult(boolean valid, String message) {
        this.valid = valid;
        this.message = message;
    }
    public boolean valid(){ return valid; }
    public String message(){ return message; }
    @Override public int hashCode(){return java.util.Objects.hash(valid,message);}
    @Override public boolean equals(Object o){if(!(o instanceof NfiValidationResult))return false; NfiValidationResult that=(NfiValidationResult)o;return java.util.Objects.equals(valid,that.valid) && java.util.Objects.equals(message,that.message);}

    private static final NfiValidationResult OK = new NfiValidationResult(true, "");

    public static NfiValidationResult ok() {
        return OK;
    }

    public static NfiValidationResult error(String message) {
        return new NfiValidationResult(false, message);
    }
}
