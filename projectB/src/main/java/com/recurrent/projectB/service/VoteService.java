package com.recurrent.projectB.service;

import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.entity.User;
import com.recurrent.projectB.entity.Vote;
import com.recurrent.projectB.repository.VoteRepository;
import com.recurrent.projectB.repository.VoteRepository.VoteRanking;

import lombok.RequiredArgsConstructor;

/**
 * 商品投票処理
 */
@Service
@RequiredArgsConstructor
public class VoteService {

	private final VoteRepository voteRepository;
	private final JdbcTemplate jdbcTemplate;

	/**
	 * 商品に投票する
	 *
	 * ・販売中の商品のみ投票可能
	 * ・有効な会員のみ投票可能
	 * ・投票券を1枚消費する
	 * ・投票履歴を登録する
	 * ・投票券の過剰消費を防止する
	 */
	@Transactional
	public VoteRanking vote(Integer userId, Integer productId) {

		// 販売中の商品を確認
		String productName = jdbcTemplate.query(
				"""
						SELECT name
						FROM products
						WHERE product_id = ?
						  AND sales_status = '販売中'
						FOR SHARE
						""",
				rs -> rs.next() ? rs.getString("name") : null,
				productId);

		// 商品が存在しない場合・販売停止中の場合
		if (productName == null) {
			throw new IllegalArgumentException(
					"この商品には投票できません。");
		}

		// 投票券を1枚消費する
		// 有効な会員かつ投票券が1枚以上ある場合のみ更新
		int updated = jdbcTemplate.update(
				"""
						UPDATE users
						SET voting_tickets = voting_tickets - 1
						WHERE user_id = ?
						  AND status = ?
						  AND voting_tickets > 0
						""",
				userId,
				User.STATUS_ACTIVE);

		// 投票券不足・退会済みの場合
		if (updated == 0) {
			throw new IllegalStateException(
					"投票券が不足しているか、投票できない会員です。");
		}

		// 投票履歴を登録
		Vote vote = new Vote();
		vote.setUserId(userId);
		vote.setProductId(productId);

		// 投票履歴を登録し、DBに反映
		voteRepository.saveAndFlush(vote);

	// 投票後の最新ランキングを取得
		return findRankingByProductId(productId)
		        .orElseThrow(() -> new IllegalStateException(
		                "投票後のランキング情報を取得できませんでした。"));
	}
	
	/**
	 * 商品IDから人気ランキング情報を取得する
	 *
	 * ・商品詳細画面の順位・得票数表示に使用
	 * ・投票完了時のメッセージ表示に使用
	 * ・販売停止中などランキング対象外の商品は空を返す
	 *
	 * @param productId 商品ID
	 * @return 商品のランキング情報
	 */
	public Optional<VoteRanking> findRankingByProductId(
	        Integer productId) {

	    // 人気ランキング一覧から対象商品を取得
	    return voteRepository.findVoteRanking()
	            .stream()
	            .filter(item -> productId.equals(item.getProductId()))
	            .findFirst();
	}
}