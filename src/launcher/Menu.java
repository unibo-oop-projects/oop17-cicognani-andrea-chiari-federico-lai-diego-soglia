package launcher;

import com.almasb.fxgl.app.FXGL;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.scene.FXGLMenu;
import com.almasb.fxgl.scene.menu.MenuType;
import com.almasb.fxgl.util.Supplier;

import javafx.geometry.Pos;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import launcher.MowerApp;

/**

 * @author

 */

public class Menu extends FXGLMenu {



    private VBox vbox = new VBox(50);

    private Node menuBody;

    private static String profile;

    public Menu(GameApplication app, MenuType type) {

        super(app, type);



        menuBody = type == MenuType.MAIN_MENU

                ? createMenuBodyMainMenu()

                : createMenuBodyGameMenu();



        vbox.getChildren().addAll(new Pane(), new Pane());

        vbox.setTranslateX(50);

        vbox.setTranslateY(50);



        contentRoot.setTranslateX(280);

        contentRoot.setTranslateY(154);



        menuRoot.getChildren().add(vbox);

        contentRoot.getChildren().add(EMPTY);



        vbox.getChildren().set(0, makeMenuBar());



        activeProperty().addListener((observable, wasActive, isActive) -> {

            if (!isActive) {

                // the scene is no longer active so reset everything

                // so that next time scene is active everything is loaded properly

                switchMenuTo(menuBody);

                switchMenuContentTo(EMPTY);

            }

        });

    }



    @Override

    protected Node createBackground(double width, double height) {

        return FXGL.getAssetLoader().loadTexture("menu.png");

    }



    @Override

    protected Node createTitleView(String title) {

        Text titleView = FXGL.getUIFactory().newText(app.getSettings().getTitle(), 60);

        titleView.setTranslateY(50);
        titleView.setTranslateX(400);
        titleView.setFill(Color.WHITE);

        return titleView;

    }



    @Override

    protected Node createVersionView(String version) {

        Text view = FXGL.getUIFactory().newText(version, 16);

        view.setTranslateX(app.getWidth() - view.getLayoutBounds().getWidth());

        view.setTranslateY(20);

        view.setVisible(false);

        return view;

    }

    public static String getProfileName(){

    	return profile;

    }



    @Override

    protected Node createProfileView(String profileName) {

    	profile=profileName;
        Text view = FXGL.getUIFactory().newText(profileName, 24);

        view.setTranslateX(app.getWidth() - view.getLayoutBounds().getWidth());

        view.setTranslateY(50);

        view.setVisible(false);

        return view;

    }



    @Override

    protected void switchMenuTo(Node menuBox) {

        vbox.getChildren().set(1, menuBox);

    }



    @Override

    protected void switchMenuContentTo(Node content) {

        contentRoot.getChildren().set(0, content);

    }



    private HBox makeMenuBar() {

        ToggleButton tb1 = new ToggleButton("MAIN MENU",FXGL.getAssetLoader().loadTexture("menuimage.png"));

        ToggleButton tb2 = new ToggleButton("OPTIONS", FXGL.getAssetLoader().loadTexture("option.png"));


        tb1.setText("menu");
        tb2.setText("options");
        tb1.setTextFill(Color.WHITE);
        tb2.setTextFill(Color.WHITE);


        tb1.setFont(FXGL.getUIFactory().newFont(25));

        tb2.setFont(FXGL.getUIFactory().newFont(25));
        tb1.setStyle("-fx-base: green;");
        tb2.setStyle("-fx-base: green;");

        ToggleGroup group = new ToggleGroup();

        tb1.setToggleGroup(group);

        tb2.setToggleGroup(group);

        tb1.setUserData(menuBody);

        tb2.setUserData(makeOptionsMenu());

        tb1.setOnAction(e -> switchMenuContentTo(EMPTY));
        tb2.setOnAction(e -> switchMenuContentTo(EMPTY));


        group.selectedToggleProperty().addListener((obs, old, newToggle) -> {

            if (newToggle == null) {

                group.selectToggle(old);

                return;

            }

            switchMenuTo((Node)newToggle.getUserData());

        });

        group.selectToggle(tb1);

        HBox hbox = new HBox(10, tb1, tb2);

        hbox.setAlignment(Pos.TOP_CENTER);

        return hbox;

    }



    private VBox createMenuBodyMainMenu() {



        Button btnNew = createActionButton("go!", this::fireNewGame);
        Button btnGamemode = createContentButton("select mode", () -> new MenuContent(createGamemodeMenu()));
        Button btnScore = createContentButton("donttouchbitch", () -> new MenuContent(createScoreMenu()));
        Button btnExit = createActionButton("exit", this::fireExit);


        return new VBox(10, btnNew, btnGamemode, btnScore, btnExit);

    }

    private VBox createScoreMenu() {
    	Button btnClassic = FXGL.getUIFactory().newButton("classic mode");
    	btnClassic.setOnAction(e -> MowerApp.gameMode=false);

        Button btnHard = FXGL.getUIFactory().newButton("hard mode");
        btnHard.setOnAction(e -> MowerApp.gameMode=true);

        return new VBox(10, btnClassic, btnHard);

    }

    private VBox createGamemodeMenu() {
    	Button btnClassic = FXGL.getUIFactory().newButton("classic mode");
    	btnClassic.setOnAction(e -> MowerApp.gameMode=false);

        Button btnHard = FXGL.getUIFactory().newButton("hard mode");
        btnHard.setOnAction(e -> MowerApp.gameMode=true);
        //VBox box = new VBox(10, btnClassic, btnHard);
        //box.setTranslateY(22);
        return new VBox(10, btnClassic, btnHard);
        //return box;
    }

    private VBox createMenuBodyGameMenu() {

        Button btnResume = createActionButton("resume", this::fireResume);

        Button btnExit = createActionButton("exit", this::fireExitToMainMenu);



        return new VBox(10, btnResume, btnExit);

    }



    private VBox makeOptionsMenu() {



        Button btnControls = createContentButton("controls", this::createContentControls);

        Button btnAudio = createContentButton("audio", this::createContentAudio);



        return new VBox(10, btnControls, btnAudio);

    }



    /**

     * Creates a new button with given name that performs given action on click/press.

     *

     * @param name  button name

     * @param action button action

     * @return new button

     */

    protected final Button createActionButton(String name, Runnable action) {

        Button btn = FXGL.getUIFactory().newButton(name);

        btn.setOnAction(e -> action.run());

        return btn;

    }


    /**

     * Creates a new button with given name that sets given content on click/press.

     *

     * @param name  button name

     * @param contentSupplier content supplier

     * @return new button

     */

    @SuppressWarnings("unchecked")

    protected final Button createContentButton(String name, Supplier<MenuContent> contentSupplier) {

        Button btn = FXGL.getUIFactory().newButton(name);

        btn.setUserData(contentSupplier);

        btn.setOnAction(e -> switchMenuContentTo(((Supplier<MenuContent>)btn.getUserData()).get()));

        return btn;

    }

}

