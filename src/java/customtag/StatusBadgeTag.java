package customtag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;
import java.io.IOException;

/**
 * Custom Tag: Hiển thị badge trạng thái đặt tour
 * Sử dụng: <my:statusBadge status="${booking.status}" />
 */
public class StatusBadgeTag extends SimpleTagSupport {
    private String status;

    public void setStatus(String status) { this.status = status; }

    @Override
    public void doTag() throws JspException, IOException {
        JspWriter out = getJspContext().getOut();
        if (status == null) { out.print("<span class=\"badge bg-secondary\">Không xác định</span>"); return; }
        String badgeClass, label;
        switch (status.toUpperCase()) {
            case "CONFIRMED": badgeClass = "bg-success"; label = "Đã duyệt"; break;
            case "PAID":      badgeClass = "bg-info text-dark"; label = "Đã thanh toán"; break;
            case "PENDING":   badgeClass = "bg-warning text-dark"; label = "Chờ duyệt"; break;
            case "COMPLETED": badgeClass = "bg-primary"; label = "Hoàn thành"; break;
            case "CANCELLED": badgeClass = "bg-danger"; label = "Đã hủy"; break;
            case "REFUNDED":  badgeClass = "bg-secondary"; label = "Đã hoàn tiền"; break;
            case "NOT_STARTED": badgeClass = "bg-secondary"; label = "Chưa khởi hành"; break;
            case "IN_PROGRESS": badgeClass = "bg-primary"; label = "Đang thực hiện"; break;
            default:          badgeClass = "bg-secondary"; label = status; break;
        }
        out.print("<span class=\"badge " + badgeClass + "\">" + label + "</span>");
    }
}
