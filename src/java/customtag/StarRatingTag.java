package customtag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;
import java.io.IOException;

/**
 * Custom Tag: Hiển thị sao đánh giá (1-5 sao)
 * Sử dụng: <my:stars rating="${review.rating}" />
 */
public class StarRatingTag extends SimpleTagSupport {
    private double rating;
    private boolean showCount = false;
    private int count = 0;

    public void setRating(double rating) { this.rating = rating; }
    public void setShowCount(boolean showCount) { this.showCount = showCount; }
    public void setCount(int count) { this.count = count; }

    @Override
    public void doTag() throws JspException, IOException {
        JspWriter out = getJspContext().getOut();
        out.print("<span class=\"star-rating\">");
        for (int i = 1; i <= 5; i++) {
            if (i <= Math.floor(rating)) {
                out.print("<i class=\"bi bi-star-fill text-warning\"></i>");
            } else if (i <= rating + 0.5) {
                out.print("<i class=\"bi bi-star-half text-warning\"></i>");
            } else {
                out.print("<i class=\"bi bi-star text-warning\"></i>");
            }
        }
        if (showCount) {
            out.print("<span class=\"ms-1 text-muted small\">(" + count + " đánh giá)</span>");
        }
        out.print("</span>");
    }
}
