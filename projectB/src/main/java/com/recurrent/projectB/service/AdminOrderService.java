package com.recurrent.projectB.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectB.repository.OrderRepository;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 管理者側の注文管理
 */
@Service
@RequiredArgsConstructor
public class AdminOrderService {

	private final JdbcTemplate jdbcTemplate;
	private final OrderRepository orderRepository;

	/**
	 * 管理者側の注文一覧を取得
	 */
	@Transactional(readOnly = true)
	public List<OrderRow> getOrderList() {

		String sql = """
				SELECT
				    o.order_id,
				    o.ordered_at,
				    u.name AS member_name,
				    o.total_amount,
				    o.shipping_postal_code,
				    o.shipping_address,
				    o.shipping_status,
				    od.product_name,
				    od.quantity
				FROM orders o
				INNER JOIN users u
				    ON o.user_id = u.user_id
				LEFT JOIN order_details od
				    ON o.order_id = od.order_id
				ORDER BY
				    o.ordered_at DESC,
				    o.order_id DESC,
				    od.order_detail_id ASC
				""";

		// 注文番号ごとに商品をまとめる
		return jdbcTemplate.query(sql, rs -> {

			Map<Integer, OrderRow> orderMap = new LinkedHashMap<>();

			while (rs.next()) {

				Integer orderId = rs.getInt("order_id");

				OrderRow order = orderMap.get(orderId);

				// 初めて取得する注文の場合
				if (order == null) {

					order = new OrderRow(
							orderId,
							rs.getTimestamp("ordered_at")
									.toLocalDateTime(),
							rs.getString("member_name"),
							new ArrayList<>(),
							rs.getInt("total_amount"),
							rs.getString("shipping_postal_code"),
							rs.getString("shipping_address"),
							rs.getString("shipping_status"));

					orderMap.put(orderId, order);
				}

				// 注文した商品名・数量を追加
				String productName = rs.getString("product_name");

				if (productName != null) {
					order.getProducts().add(
							productName + " ×"
									+ rs.getInt("quantity"));
				}
			}

			return new ArrayList<>(orderMap.values());
		});
	}

	/**
	 * 注文受付から発送準備中に変更
	 */
	@Transactional
	public boolean prepareOrder(Integer orderId) {

	    int updated = orderRepository.prepareOrder(orderId);

	    return updated == 1;
	}

	/**
	 * 発送準備中から発送済みに変更
	 * 発送成功時に投票券を付与
	 */
	@Transactional
	public boolean shipOrder(Integer orderId) {

	    int updated = orderRepository.shipOrder(
	            orderId, LocalDateTime.now());

	    // 発送処理に失敗した場合は投票券を付与しない
	    if (updated != 1) {
	        return false;
	    }

	    // 購入した商品の合計数量分、投票券を付与
	    grantVotingTickets(orderId);

	    return true;
	}

	/**
	 * 管理者による注文キャンセル
	 */
	@Transactional
	public boolean cancelOrderByAdmin(Integer orderId) {

	    int updated = orderRepository.cancelOrderByAdmin(
	            orderId, LocalDateTime.now());

	    return updated == 1;
	}
	
	/**
	 * 発送時に投票券を付与
	 * 購入商品1個につき投票券1枚
	 */
	private void grantVotingTickets(Integer orderId) {

		String sql = """
				UPDATE users u
				INNER JOIN orders o
				    ON u.user_id = o.user_id
				INNER JOIN (
				    SELECT
				        order_id,
				        SUM(quantity) AS ticket_count
				    FROM order_details
				    WHERE order_id = ?
				    GROUP BY order_id
				) od
				    ON o.order_id = od.order_id
				SET u.voting_tickets =
				    u.voting_tickets + od.ticket_count
				WHERE o.order_id = ?
				  AND o.shipping_status = '発送済み'
				""";

		int updated = jdbcTemplate.update(
				sql, orderId, orderId);

		// 投票券を付与できなかった場合
		if (updated != 1) {
			throw new IllegalStateException(
					"投票券の付与に失敗しました。");
		}
	}
	
	/**
	 * 発送時に付与する投票券の枚数を取得
	 * 購入商品1個につき投票券1枚
	 */
	@Transactional(readOnly = true)
	public int getVotingTicketCount(Integer orderId) {

	    String sql = """
	            SELECT COALESCE(SUM(quantity), 0)
	            FROM order_details
	            WHERE order_id = ?
	            """;

	    Integer ticketCount = jdbcTemplate.queryForObject(
	            sql, Integer.class, orderId);

	    return ticketCount == null ? 0 : ticketCount;
	}

	/**
	 * 注文一覧画面の表示用データ
	 */
	@Getter
	@AllArgsConstructor
	public static class OrderRow {

		private Integer orderId;
		private LocalDateTime orderedAt;
		private String memberName;
		private List<String> products;
		private Integer totalAmount;
		private String shippingPostalCode;
		private String shippingAddress;
		private String shippingStatus;
	}
}