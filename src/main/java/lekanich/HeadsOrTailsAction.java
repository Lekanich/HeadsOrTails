package lekanich;

import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import icons.HeadsOrTailsIcons;
import org.jetbrains.annotations.NotNull;

public class HeadsOrTailsAction extends AnAction {
	private static final double EDGE_CONST = 1.0E-9;
	private static final double HALF_CONST = 0.5 + EDGE_CONST / 10;

	public enum Coin {
		HEAD("heads.or.tails.head"),
		TAIL("heads.or.tails.tail"),
		EDGE("heads.or.tails.edge");

		private final String key;

		Coin(final String key) {
			this.key = key;
		}

		public String getKey() {
			return key;
		}
	}

	@Override
	public void actionPerformed(@NotNull final AnActionEvent e) {
		Coin result = flipCoin();

		String title = HeadsOrTailsBundle.message("heads.or.tails.title");
		int index = (int) (HeadsOrTailsBundle.getFunnyIntrosSize() * Math.random());
		String subTitle = HeadsOrTailsBundle.getFunnyIntrosByIndex(index);
		String message = HeadsOrTailsBundle.message(result.getKey());

		notify(e, title, subTitle, message);
	}

	public static Coin flipCoin() {
		return flipCoin(Math.random());
	}

	static Coin flipCoin(final double result) {
		if (result <= EDGE_CONST) {
			return Coin.EDGE;
		} else if (result < HALF_CONST) {
			return Coin.HEAD;
		} else {
			return Coin.TAIL;
		}
	}

	private void notify(@NotNull final AnActionEvent e,
						final String title,
						final String subTitle,
						final String message) {
		NotificationGroupManager.getInstance().getNotificationGroup("Heads or Tails")
				.createNotification(message, NotificationType.INFORMATION)
				.setTitle(title)
				.setSubtitle(subTitle)
				.setIcon(HeadsOrTailsIcons.COIN)
				.notify(e.getProject());
	}

	@Override
	public boolean isDumbAware() {
		return true;
	}
}
