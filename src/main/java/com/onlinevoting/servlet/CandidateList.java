package com.onlinevoting.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import com.onlinevoting.dao.CandidatesDao;
import com.onlinevoting.dao.CandidatesDaoImpl;
import com.onlinevoting.model.Candidates;
import com.onlinevoting.model.Voter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/candidatelist")
public class CandidateList extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private CandidatesDao candidateDao;

    public void init() throws ServletException {
        try {
            candidateDao = new CandidatesDaoImpl();
        } catch (SQLException e) {
            throw new ServletException("error in" + getClass(), e);
        }
    }

    public void destroy() {
        try {
            candidateDao.cleanUp();
        } catch (SQLException e) {
            throw new RuntimeException("error in " + getClass(), e);
        }
    }
    
    

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);
        Voter voter = (session != null) ? (Voter) session.getAttribute("voter") : null;

        if (voter == null) {
            response.sendRedirect("login.html");
            return;
        }

        // Check for action parameter
        String action = request.getParameter("action");
        String idParam = request.getParameter("id");

        // Handle DELETE action
        if ("delete".equals(action) && idParam != null) {
            handleDelete(request, response, idParam);
            return;
        }

        // Handle UPDATE action - show update form
        if ("update".equals(action) && idParam != null) {
            showUpdateForm(request, response, idParam);
            return;
        }

        // Default: Show candidate list
        showCandidateList(request, response, voter);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        Voter voter = (session != null) ? (Voter) session.getAttribute("voter") : null;

        if (voter == null) {
            response.sendRedirect("login.html");
            return;
        }

        // Check if it's an update request
        String action = request.getParameter("action");
        
        if ("update".equals(action)) {
            handleUpdate(request, response);
        } else {
            // Default behavior
            doGet(request, response);
        }
    }

    // Method to display candidate list
    private void showCandidateList(HttpServletRequest request, HttpServletResponse response, Voter voter)
            throws ServletException, IOException {
        
        try (PrintWriter pw = response.getWriter()) {
            List<Candidates> list = candidateDao.allCandidates();
            
            pw.println("<!DOCTYPE html>");
            pw.println("<html><head><title>Candidate List</title>");
            pw.println("<style>");
            pw.println("body { font-family: Arial, sans-serif; margin: 20px; background-color: #f4f4f4; }");
            pw.println(".container { max-width: 1000px; margin: 0 auto; background: white; padding: 30px; border-radius: 10px; }");
            pw.println("h2 { color: #333; }");
            pw.println("table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
            pw.println("th, td { padding: 12px; text-align: left; border: 1px solid #ddd; }");
            pw.println("th { background-color: #007bff; color: white; }");
            pw.println("tr:nth-child(even) { background-color: #f9f9f9; }");
            pw.println("tr:hover { background-color: #f1f1f1; }");
            pw.println("a { color: #007bff; text-decoration: none; padding: 5px 10px; border: 1px solid #007bff; border-radius: 3px; margin: 2px; }");
            pw.println("a:hover { background: #007bff; color: white; }");
            pw.println(".delete-link { color: #dc3545; border-color: #dc3545; }");
            pw.println(".delete-link:hover { background: #dc3545; }");
            pw.println("</style></head><body>");
            
            pw.println("<div class='container'>");
            pw.println("<h3><a href='admin'>Go BACK </a></h3>");
            pw.println("<h2>Hello, " + voter.getFirst_name() + " " + voter.getLast_name() + "</h2>");
            pw.println("<h3>All Candidates</h3>");
            
            pw.println("<table>");
            pw.println("<thead>");
            pw.println("<tr>");
            pw.println("<th>ID</th>");
            pw.println("<th>Name</th>");
            pw.println("<th>Party</th>");
            pw.println("<th>Votes</th>");
            pw.println("<th>Action</th>");
            pw.println("<th>Action</th>");
            pw.println("</tr>");
            pw.println("</thead>");
            pw.println("<tbody>");
            
            list.forEach(c -> {
                pw.println("<tr>");
                pw.println("<td>" + c.getId() + "</td>");
                pw.println("<td>" + c.getName() + "</td>");
                pw.println("<td>" + c.getParty() + "</td>");
                pw.println("<td>" + c.getVotes() + "</td>");
                pw.println("<td><a href='candidatelist?id=" + c.getId() + "&action=update'>Update</a></td>");
                pw.println("<td><a href='candidatelist?id=" + c.getId() + "&action=delete' class='delete-link' onclick='return confirm(\"Are you sure you want to delete this candidate?\")'>Delete</a></td>");
                pw.println("</tr>");
            });
            
            pw.println("</tbody>");
            pw.println("</table>");
            pw.println("</div>");
            pw.println("</body></html>");
        } catch (SQLException e) {
            throw new ServletException("error in " + getClass(), e);
        }
    }

    // Method to show update form
    private void showUpdateForm(HttpServletRequest request, HttpServletResponse response, String idParam)
            throws ServletException, IOException {
        
        try (PrintWriter pw = response.getWriter()) {
            int id = Integer.parseInt(idParam);
            
            System.out.println("UPDATE REQUEST - Candidate ID: " + id);
            
            // Get candidate details
            List<Candidates> list = candidateDao.allCandidates();
            Candidates candidate = list.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);
            
            if (candidate == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Candidate not found");
                return;
            }
            
            pw.println("<!DOCTYPE html>");
            pw.println("<html><head><title>Update Candidate</title>");
            pw.println("<style>");
            pw.println("body { font-family: Arial, sans-serif; margin: 40px; background-color: #f4f4f4; }");
            pw.println(".container { max-width: 500px; margin: 0 auto; background: white; padding: 30px; border-radius: 10px; }");
            pw.println("h2 { color: #333; }");
            pw.println("label { display: block; margin: 15px 0 5px; color: #555; }");
            pw.println("input { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 5px; box-sizing: border-box; }");
            pw.println(".btn { padding: 10px 20px; margin: 20px 5px 0 0; border: none; border-radius: 5px; cursor: pointer; }");
            pw.println(".btn-submit { background: #28a745; color: white; }");
            pw.println(".btn-cancel { background: #6c757d; color: white; text-decoration: none; display: inline-block; text-align: center; }");
            pw.println("</style></head><body>");
            
            pw.println("<div class='container'>");
            pw.println("<h2>Update Candidate</h2>");
            pw.println("<form method='post' action='candidatelist'>");
            pw.println("<input type='hidden' name='action' value='update'>");
            pw.println("<input type='hidden' name='id' value='" + candidate.getId() + "'>");
            pw.println("<label>Name:</label>");
            pw.println("<input type='text' name='name' value='" + candidate.getName() + "' required>");
            pw.println("<label>Party:</label>");
            pw.println("<input type='text' name='party' value='" + candidate.getParty() + "' required>");
            pw.println("<button type='submit' class='btn btn-submit'>Update</button>");
            pw.println("<a href='candidatelist' class='btn btn-cancel'>Cancel</a>");
            pw.println("</form>");
            pw.println("</div>");
            pw.println("</body></html>");
        } catch (SQLException e) {
            throw new ServletException("error in " + getClass(), e);
        }
    }

    // Method to handle update
    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String idParam = request.getParameter("id");
        String name = request.getParameter("name");
        String party = request.getParameter("party");
        
        System.out.println("PATCH/UPDATE REQUEST:");
        System.out.println("ID: " + idParam);
        System.out.println("Name: " + name);
        System.out.println("Party: " + party);
        
        try {
            int id = Integer.parseInt(idParam);
            
            // Call DAO update method (you'll implement this)
            candidateDao.updateCandidate(id, name, party);
            
            System.out.println("Candidate updated successfully!");
            
            // Redirect back to list
            response.sendRedirect("candidatelist");
        } catch (SQLException e) {
            throw new ServletException("error in " + getClass(), e);
        }
    }

    // Method to handle delete
    private void handleDelete(HttpServletRequest request, HttpServletResponse response, String idParam)
            throws ServletException, IOException {
        
        System.out.println("DELETE REQUEST - Candidate ID: " + idParam);
        
        try {
            int id = Integer.parseInt(idParam);
            
            // Call DAO delete method (you'll implement this)
            candidateDao.deleteCandidate(id);
            
            System.out.println("Candidate deleted successfully!");
            
            // Redirect back to list
            response.sendRedirect("candidatelist");
        } catch (SQLException e) {
            throw new ServletException("error in " + getClass(), e);
        }
    }
}