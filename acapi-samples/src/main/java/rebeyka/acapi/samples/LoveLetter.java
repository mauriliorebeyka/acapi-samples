package rebeyka.acapi.samples;

import com.rebeyka.acapi.actionables.Actionable;
import com.rebeyka.acapi.actionables.MoveCardActionable;
import com.rebeyka.acapi.actionables.gameflow.EndTurnActionable;
import com.rebeyka.acapi.builders.GameFlowBuilder;
import com.rebeyka.acapi.builders.GameSetup;
import com.rebeyka.acapi.check.Checker;
import com.rebeyka.acapi.check.PlayableCheck;
import com.rebeyka.acapi.check.PlayerCheck;
import com.rebeyka.acapi.entities.Card;
import com.rebeyka.acapi.entities.Deck;
import com.rebeyka.acapi.entities.Game;
import com.rebeyka.acapi.entities.Player;
import com.rebeyka.acapi.entities.Types;
import com.rebeyka.acapi.entities.gameflow.NextPlayerFirstPlayerPolicy;
import com.rebeyka.acapi.entities.gameflow.Play;
import com.rebeyka.acapi.entities.gameflow.RoundRobinGameFlow;
import com.rebeyka.acapi.entities.gameflow.Trigger;
import com.rebeyka.acapi.view.VisibilityType;

public class LoveLetter extends GameSetup {

	public LoveLetter() {
		super(2, 6);
	}

	@Override
	public String getDescription() {
		return "Love Letter";
	}

	@Override
	public void playerSetup(Player player) {
		Game game = player.getGame();
		player.getDeck("hand");
		player.getAttribute("favour", Types.INT).setValue(0);
		player.getAttribute("spy", Types.BOOLEAN).setValue(false);
		player.getAttribute("handmaid", Types.BOOLEAN).setValue(false);
		player.getAttribute("alive", Types.BOOLEAN).setValue(true);

		Actionable drawCard = new MoveCardActionable("draw", player.getDeck("hand"), game.NOBODY.getDeck("main"));
		Play.Builder builder = new Play.Builder().actionable(drawCard).id("draw").origin(player).game(game)
				.condition(Checker.whenPlayable().isActivePlayer().happened("EndTurn").last());
		player.getPlays().add(builder.build());
		player.getPlays().add(new Play.Builder().actionable(new EndTurnActionable(false)).id("end turn").origin(player)
				.condition(Checker.whenPlayable().isActivePlayer()).build());

		game.registerAfterTrigger(new Trigger(player.getPlay("draw"), "EndTurn"));
	}

	@Override
	public void gameSetup(Game game) {
		game.setGameFlow(new RoundRobinGameFlow(
				new GameFlowBuilder(game).withFirstPlayerPolicy(new NextPlayerFirstPlayerPolicy())
						.withPassingCondition(Checker.whenPlayer().attribute("alive").sameValueAs(true))));

		Deck mainDeck = game.NOBODY.getDeck("Main");
		mainDeck.setVisibilityType(VisibilityType.PRIVATE);

		PlayerCheck currentPlayer = Checker.whenPlayer().isCurrentPlayer();
		PlayableCheck validTarget = Checker.whenPlayable().isPlayer().attribute("alive").sameValueAs(true).attribute("handmaid").sameValueAs(false);

		Card guard1 = game.createCard("guard1", game.NOBODY);
		mainDeck.add(guard1);
		Card guard2 = game.createCard("guard2", game.NOBODY);
		mainDeck.add(guard2);

	}

	public static void main(String[] args) {
		GameSetup gameSetup = new LoveLetter();
		gameSetup.addPlayer("player 1");
		gameSetup.addPlayer("Player 2");
		Game game = gameSetup.newGame();
		game.getGameFlow().getCurrentPlayer();
//		game.declarePlay(game.getGameFlow().getCurrentPlayer().getPlay("draw"));
//		game.declarePlay(game.getGameFlow().getCurrentPlayer().getPlay("end turn"));
		game.executeAll();
		game.getPlayers().stream().forEach(p -> System.out.println(p.getDeck("hand").getAll()));
	}

}
