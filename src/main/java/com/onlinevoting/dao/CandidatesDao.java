package com.onlinevoting.dao;

import java.sql.SQLException;
import java.util.List;

import com.onlinevoting.dto.CandidateNameDto;
import com.onlinevoting.model.Candidates;

public interface CandidatesDao extends BaseDao {

	public List<CandidateNameDto> listAllCandidatesNames() throws SQLException;

	public List<Candidates> topCandidates() throws SQLException;

	public List<Candidates> allCandidates() throws SQLException;

	public int updateCandidate(int id, String name, String party) throws SQLException;

	public int deleteCandidate(int id) throws SQLException;

}
