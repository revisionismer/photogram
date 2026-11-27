package com.photogram.domain.user;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// 참고 : JpaRepository를 상속 했으면 @Repository같은 어노테이션을 안붙여줘도 IoC에 자동으로 등록된다.
public interface UserRepository extends JpaRepository<User, Long> {
	// 1-1. JPA Query Method
	Optional<User> findByUsername(String username);
	
	@Query(value = "SELECT * FROM user_tb WHERE id IN (SELECT toUserId FROM subscribe_tb WHERE fromUserId = :principalId)", nativeQuery = true)
	List<User> mSubscribeUserList(@Param(value = "principalId") Long principalId);
	
	@Query(value = """
		    SELECT u.*                         -- user_tb 테이블의 모든 사용자 정보 조회
		    FROM user_tb u                     -- user_tb 테이블을 u라는 별칭으로 지정
		    WHERE u.id <> :principalId         -- 로그인한 사용자 본인은 제외
		      AND NOT EXISTS (                 -- 아래 조건에 해당하는 구독 내역이 존재하지 않는 경우만 조회
		          SELECT 1
		          FROM subscribe_tb s          -- 구독 정보를 저장하는 subscribe_tb 테이블
		          WHERE s.fromUserId = :principalId -- 로그인한 사용자가 구독을 신청한 내역
		            AND s.toUserId = u.id      -- 조회 대상 사용자가 이미 구독 대상인지 확인
		      )
		    """, nativeQuery = true)
	List<User> findRecommendUsers(@Param(value = "principalId") Long principalId);
	
}
