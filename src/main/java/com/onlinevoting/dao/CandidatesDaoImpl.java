package com.onlinevoting.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.onlinevoting.dto.CandidateNameDto;
import com.onlinevoting.model.Candidates;
import com.onlinevoting.util.DBUtils;

public class CandidatesDaoImpl implements CandidatesDao {
	private Connection conn;
	private PreparedStatement pst1;
	private PreparedStatement pst2;
	private PreparedStatement pst3;
	private PreparedStatement pst4;
	private PreparedStatement pst5;

	public CandidatesDaoImpl() throws SQLException {
		conn = DBUtils.openConnection();
		pst1 = conn.prepareStatement("SELECT id, name FROM candidates");
		pst2 = conn.prepareStatement("SELECT * FROM candidates ORDER BY votes DESC LIMIT 2");
		pst3 = conn.prepareStatement("SELECT * FROM candidates");
		pst4 = conn.prepareStatement("UPDATE candidates SET name = ?, party = ? WHERE id = ?");
		pst5 = conn.prepareStatement("DELETE FROM candidates WHERE id = ?");
	}

	@Override
	public List<CandidateNameDto> listAllCandidatesNames() throws SQLException {
		ResultSet result = pst1.executeQuery();
		List<CandidateNameDto> candidates = new ArrayList<>();
		while (result.next()) {
			candidates.add(new CandidateNameDto(result.getInt(1), result.getString(2)));
		}
		return candidates;
	}

	@Override
	public List<Candidates> topCandidates() throws SQLException {
		ResultSet data = pst2.executeQuery();
		List<Candidates> list = new ArrayList<>();
		while (data.next()) {
			list.add(new Candidates(data.getInt(1), data.getString(2), data.getString(3), data.getInt(4)));
		}
		return list;
	}

	@Override
	public List<Candidates> allCandidates() throws SQLException {
		ResultSet data = pst3.executeQuery();
		List<Candidates> list = new ArrayList<>();
		while (data.next()) {
			list.add(new Candidates(data.getInt(1), data.getString(2), data.getString(3), data.getInt(4)));
		}
		return list;
	}

	@Override
	public int updateCandidate(int id, String name, String party) throws SQLException {
		// Set the parameters for UPDATE query
		pst4.setString(1, name);
		pst4.setString(2, party);
		pst4.setInt(3, id);

		// Execute the update
		int rowsAffected = pst4.executeUpdate();

		System.out.println("DAO UPDATE:");
		System.out.println("Candidate ID: " + id);
		System.out.println("New Name: " + name);
		System.out.println("New Party: " + party);
		System.out.println("Rows affected: " + rowsAffected);

		return rowsAffected;
	}

	@Override
	public int deleteCandidate(int id) throws SQLException {
		// Set the parameter for DELETE query
		pst5.setInt(1, id);

		// Execute the delete
		int rowsAffected = pst5.executeUpdate();

		System.out.println("DAO DELETE:");
		System.out.println("Candidate ID: " + id);
		System.out.println("Rows affected: " + rowsAffected);

		return rowsAffected;
	}

	@Override
	public void cleanUp() throws SQLException {
		if (pst1 != null) {
			pst1.close();
			pst1 = null;
		}
		if (pst2 != null) {
			pst2.close();
			pst2 = null;
		}
		if (pst3 != null) {
			pst3.close();
			pst3 = null;
		}
		if (pst4 != null) {
			pst4.close();
			pst4 = null;
		}
		if (pst5 != null) {
			pst5.close();
			pst5 = null;
		}
		DBUtils.closeConnection();
	}
}