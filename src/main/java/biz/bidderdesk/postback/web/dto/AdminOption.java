package biz.bidderdesk.postback.web.dto;

public class AdminOption {

    private String value;
    private String label;
    private String hint;

    public AdminOption() {
    }

    public AdminOption(String value, String label, String hint) {
        this.value = value;
        this.label = label;
        this.hint = hint;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }
}
