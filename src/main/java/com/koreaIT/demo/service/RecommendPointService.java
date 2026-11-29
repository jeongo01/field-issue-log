package com.koreaIT.demo.service;

import org.springframework.stereotype.Service;

import com.koreaIT.demo.dao.RecommendPointDao;
import com.koreaIT.demo.vo.RecommendPoint;
import com.koreaIT.demo.vo.ResultData;

@Service
public class RecommendPointService {
	
	private RecommendPointDao recommendPointDao;
	
	public RecommendPointService(RecommendPointDao recommendPointDao) {
		this.recommendPointDao = recommendPointDao;
	}

	public void insertPoint(int memberId, String relTypeCode, int relId) {
		recommendPointDao.insertPoint(memberId, relTypeCode, relId);
	}

	public void deletePoint(int loginedMemberId, String relTypeCode, int id) {
		recommendPointDao.deletePoint(loginedMemberId, relTypeCode, id);
	}

	public RecommendPoint getRecommendPoint(int loginedMemberId, String relTypeCode, int relId) {
		return recommendPointDao.getRecommendPoint(loginedMemberId, relTypeCode, relId);
	}

	// 좋아요 여부는 클라이언트 값이 아니라 DB의 현재 상태로 판단한다.
	public ResultData<String> toggleRecommendPoint(int memberId, String relTypeCode, int relId) {
		RecommendPoint recommendPoint = recommendPointDao.getRecommendPoint(memberId, relTypeCode, relId);

		if(recommendPoint != null) {
			recommendPointDao.deletePoint(memberId, relTypeCode, relId);
			return ResultData.from("S-1", "좋아요 취소");
		}

		recommendPointDao.insertPoint(memberId, relTypeCode, relId);
		return ResultData.from("S-2", "좋아요");
	}
}
