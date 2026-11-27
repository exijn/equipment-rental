package servlet;

import java.io.IOException;
import java.sql.SQLException;

import dao.EquipmentDAO;
import dao.MemberDAO;
import dao.RentalDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RentalServlet extends HttpServlet {
    private final MemberDAO memberDAO = new MemberDAO();
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final RentalDAO rentalDAO = new RentalDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            if ("/rentalForm".equals(request.getServletPath())) {
                showForm(request, response);
            } else if ("/rentalList".equals(request.getServletPath())) {
                showList(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException e) {
            log("대여 조회 실패", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "데이터를 불러오지 못했습니다.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getServletPath();
        if (!"/rentalInsert".equals(path) && !"/rentalReturn".equals(path)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            if ("/rentalInsert".equals(path)) {
                rentalDAO.rent(request.getParameter("member_id"), request.getParameter("equip_id"),
                        request.getParameter("due_date"));
            } else {
                long rentalId;
                try {
                    rentalId = Long.parseLong(request.getParameter("rental_id"));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("대여번호를 확인하세요.", e);
                }
                rentalDAO.returnRental(rentalId);
            }
            response.sendRedirect(request.getContextPath() + "/rentalList");
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            showFailedPost(request, response, path);
        } catch (SQLException | IllegalStateException e) {
            log("대여 처리 실패", e);
            request.setAttribute("errorMessage", "대여를 처리하지 못했습니다.");
            showFailedPost(request, response, path);
        }
    }

    private void showFailedPost(HttpServletRequest request, HttpServletResponse response, String path)
            throws ServletException, IOException {
        try {
            if ("/rentalInsert".equals(path)) {
                request.setAttribute("memberId", request.getParameter("member_id"));
                request.setAttribute("dueDate", request.getParameter("due_date"));
                showForm(request, response);
            } else {
                showList(request, response);
            }
        } catch (SQLException e) {
            log("대여 화면 재조회 실패", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "데이터를 불러오지 못했습니다.");
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        request.setAttribute("memberList", memberDAO.findAll());
        request.setAttribute("equipmentList", equipmentDAO.findAvailable());
        request.setAttribute("selectedEquipId", request.getParameter("equip_id"));
        request.getRequestDispatcher("/rentalForm.jsp").forward(request, response);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String name = request.getParameter("name");
        String status = request.getParameter("rstatus");
        if (status != null && !status.isEmpty() && !"전체".equals(status) && !"대여중".equals(status)
                && !"연체".equals(status) && !"반납완료".equals(status)) {
            request.setAttribute("errorMessage", "대여 상태를 확인하세요.");
            status = null;
        }
        request.setAttribute("rentalList", rentalDAO.findAll(name, status));
        request.setAttribute("summary", rentalDAO.summary());
        request.setAttribute("name", name);
        request.setAttribute("rstatus", status);
        request.getRequestDispatcher("/rentalList.jsp").forward(request, response);
    }
}
