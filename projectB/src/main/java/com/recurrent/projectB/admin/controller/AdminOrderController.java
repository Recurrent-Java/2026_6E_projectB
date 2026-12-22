package com.recurrent.projectB.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.recurrent.projectB.common.util.CurrentUser;
import com.recurrent.projectB.service.AdminOrderService;

import lombok.RequiredArgsConstructor;

/**
 * 管理者側の注文管理
 */
@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

	private final AdminOrderService adminOrderService;

	/**
	 * 注文一覧画面を表示
	 */
	@GetMapping
	public String list(Model model) {

		// ログイン中の管理者名を取得
		CurrentUser.get().ifPresent(user -> {
			model.addAttribute("adminName", user.getDisplayName());
		});

		// 注文一覧を取得
		model.addAttribute(
				"orders",
				adminOrderService.getOrderList());

		// 注文一覧画面へ遷移
		return "admin/order/list";
	}

	/**
	 * 注文状況を変更
	 */
	@PostMapping("/status")
	public String updateStatus(
			@RequestParam("orderId") Integer orderId,
			@RequestParam("status") String status,
			RedirectAttributes redirectAttributes) {

		boolean updated;

		// 更新完了メッセージ
		String successMessage;

		try {

			switch (status) {

				// 発送準備中に変更
				case "発送準備中":

					updated = adminOrderService.prepareOrder(orderId);

					successMessage = "注文" + orderId
							+ "を「発送準備中」に更新";

					break;

				// 発送済みに変更・投票券付与
				case "発送済み":

					// 購入数量から投票券の枚数を取得
					int ticketCount = adminOrderService.getVotingTicketCount(orderId);

					// 発送処理
					updated = adminOrderService.shipOrder(orderId);

					successMessage = "注文" + orderId
							+ "を「発送済み」に更新"
							+ "（投票券" + ticketCount + "枚を付与）";

					break;

				// 管理者によるキャンセル
				case "キャンセル":

					updated = adminOrderService.cancelOrderByAdmin(orderId);

					successMessage = "注文" + orderId
							+ "を「キャンセル済み」に更新";

					break;

				default:

					redirectAttributes.addFlashAttribute(
							"errorMessage",
							"不正な注文状況です。");

					return "redirect:/admin/orders";
			}

			// 更新に成功した場合
			if (updated) {

				redirectAttributes.addFlashAttribute(
						"successMessage",
						successMessage);

			} else {

				// 更新に失敗した場合
				redirectAttributes.addFlashAttribute(
						"errorMessage",
						"注文状況を変更できませんでした。現在の注文状況を確認してください。");
			}

		} catch (IllegalStateException e) {

			// 投票券付与などの処理に失敗した場合
			redirectAttributes.addFlashAttribute(
					"errorMessage",
					"注文状況の変更に失敗しました。");
		}

		return "redirect:/admin/orders";
	}

}