package customtag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Custom Tag: Hiển thị giá tiền VND đã format
 * Sử dụng: <my:currency value="${tour.priceAdult}" />
 */
public class CurrencyTag extends SimpleTagSupport {
    private double value;
    private String suffix = "đ";
    private boolean showZeroAsFree = false;

    public void setValue(double value) { this.value = value; }
    public void setSuffix(String suffix) { this.suffix = suffix; }
    public void setShowZeroAsFree(boolean showZeroAsFree) { this.showZeroAsFree = showZeroAsFree; }

    @Override
    public void doTag() throws JspException, IOException {
        JspWriter out = getJspContext().getOut();
        if (showZeroAsFree && value == 0) {
            out.print("Miễn phí");
            return;
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator('.');
        DecimalFormat formatter = new DecimalFormat("#,###", symbols);
        out.print(formatter.format(value) + " " + suffix);
    }
}
