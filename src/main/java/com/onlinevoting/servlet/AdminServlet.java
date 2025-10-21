package com.onlinevoting.servlet;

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

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private CandidatesDao candidateDao;

	public void init() throws ServletException {
		try {
			candidateDao = new CandidatesDaoImpl();
		} catch (SQLException e) {
			throw new ServletException("error in " + getClass(), e);
		}

	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException {

		response.setContentType("text/html");
		HttpSession session = request.getSession();
		Voter voter = (Voter) session.getAttribute("voter");

		try (PrintWriter pw = response.getWriter()) {
			if (voter == null) {
				pw.print("<p>please login</p>");
				response.sendRedirect("login.html");
			}

//			show the top candidates
			List<Candidates> list = candidateDao.topCandidates();
			pw.println("<table>");
			pw.println("<thead>");
			pw.println("<tr>");
			pw.println("<th>ID</th>");
			pw.println("<th>Name</th>");
			pw.println("<th>Party</th>");
			pw.println("<th>Votes</th>");
			;
			pw.println("</tr>");
			pw.println("</thead>");
			pw.println("<tbody>");

			list.forEach(c -> {
				pw.println("<tr>");
				pw.println("<td>" + c.getId() + "</td>");
				pw.println("<td>" + c.getName() + "</td>");
				pw.println("<td>" + c.getParty() + "</td>");
				pw.println("<td>" + c.getVotes() + "</td>");
				pw.println("</tr>");
			});

			pw.print("<h1> <a href='candidatelist'>see all candidates</a> </h1>");
			pw.print("<h1> <a href='logout'>logout</a> </h1>");

		} catch (Exception e) {

			throw new ServletException("error in " + getClass(), e);
		}

	}

	public void destroy() {
		try {
			candidateDao.cleanUp();
		} catch (SQLException e) {
			// TODO Auto-generated catch block

			throw new RuntimeException("error in " + getClass(), e);
		}

	}
}
