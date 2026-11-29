package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import dao.EquipmentDAO;
import dao.RentalDAO;
import dto.EquipmentDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class EquipmentServlet extends HttpServlet {
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final RentalDAO rentalDAO = new RentalDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            if ("/equipList".equals(path)) {
                showList(request, response);
            } else if ("/equipForm".equals(path)) {
                String equipId = request.getParameter("equip_id");
                if (equipId == null || equipId.isEmpty()) {
                    request.setAttribute("mode", "insert");
                } else {
                    EquipmentDTO equipment = equipmentDAO.findById(equipId);
                    if (equipment == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "존재하지 않는 기자재입니다.");
                        return;
                    }
                    request.setAttribute("equipment", equipment);
                    request.setAttribute("mode", "update");
                }
                request.getRequestDispatcher("/equipForm.jsp").forward(request, response);
            } else if ("/index".equals(path)) {
                Map<String, Integer> summary = new HashMap<>(equipmentDAO.countByStatus());
                summary.putAll(rentalDAO.summary());
                request.setAttribute("summary", summary);
                request.getRequestDispatcher("/index.jsp").forward(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException e) {
            log("기자재 조회 실패", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "데이터를 불러오지 못했습니다.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getServletPath();
        if (!"/equipInsert".equals(path) && !"/equipUpdate".equals(path) && !"/equipDelete".equals(path)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        EquipmentDTO equipment = new EquipmentDTO(request.getParameter("equip_id"), request.getParameter("equip_name"),
                request.getParameter("category"), request.getParameter("location"), request.getParameter("status"));
        try {
            if ("/equipInsert".equals(path)) equipmentDAO.insert(equipment);
            if ("/equipUpdate".equals(path)) equipmentDAO.update(equipment);
            if ("/equipDelete".equals(path)) equipmentDAO.delete(equipment.getEquipId());
            response.sendRedirect(request.getContextPath() + "/equipList");
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            if ("/equipDelete".equals(path)) {
                try {
                    showList(request, response);
                } catch (SQLException ex) {
                    log("기자재 목록 조회 실패", ex);
                    response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "데이터를 불러오지 못했습니다.");
                }
            } else {
                request.setAttribute("equipment", equipment);
                request.setAttribute("mode", "/equipInsert".equals(path) ? "insert" : "update");
                request.getRequestDispatcher("/equipForm.jsp").forward(request, response);
            }
        } catch (SQLException | IllegalStateException e) {
            log("기자재 처리 실패", e);
            request.setAttribute("errorMessage", "기자재를 처리하지 못했습니다.");
            if ("/equipDelete".equals(path)) {
                try {
                    showList(request, response);
                } catch (SQLException ex) {
                    log("기자재 목록 조회 실패", ex);
                    response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "데이터를 불러오지 못했습니다.");
                }
            } else {
                request.setAttribute("equipment", equipment);
                request.setAttribute("mode", "/equipInsert".equals(path) ? "insert" : "update");
                request.getRequestDispatcher("/equipForm.jsp").forward(request, response);
            }
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String keyword = request.getParameter("keyword");
        String category = request.getParameter("category");
        String status = request.getParameter("status");
        if (category != null && !category.isEmpty() && !"전체".equals(category)
                && !"전자기기".equals(category) && !"촬영장비".equals(category) && !"기타".equals(category)) {
            request.setAttribute("errorMessage", "분류를 확인하세요.");
            category = null;
        }
        if (status != null && !status.isEmpty() && !"전체".equals(status)
                && !"대여가능".equals(status) && !"대여중".equals(status) && !"수리중".equals(status)) {
            request.setAttribute("errorMessage", "기자재 상태를 확인하세요.");
            status = null;
        }
        request.setAttribute("equipmentList", equipmentDAO.findAll(keyword, category, status));
        request.setAttribute("keyword", keyword);
        request.setAttribute("category", category);
        request.setAttribute("status", status);
        request.getRequestDispatcher("/equipList.jsp").forward(request, response);
    }
}
