package exemples.s3_qdev_dragdemo2;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {
  @Override
  public void start(Stage stage) {
    TreeItem<String> root = sampleData();
    TreeView<String> tree = new TreeView<>(root);
    tree.setShowRoot(true);
    tree.setCellFactory(tv -> new DndTreeCell());

    Label hint = new Label("Drag nodes to reorder or move into folders.\n" +
        "Drop above/below to reorder as siblings, or on a folder to move inside.");

    VBox left = new VBox(hint, tree);
    VBox.setVgrow(tree, Priority.ALWAYS);

    BorderPane rootPane = new BorderPane(left);

    stage.setTitle("JavaFX Drag & Drop on TreeView");
    stage.setScene(new Scene(rootPane, 900, 600));
    stage.show();
  }

  private TreeItem<String> sampleData() {
    TreeItem<String> root = new TreeItem<>("Workspace");
    root.setExpanded(true);

    TreeItem<String> projA = new TreeItem<>("Project A");
    projA.setExpanded(true);
    projA.getChildren().addAll(
        new TreeItem<>("README.md"),
        new TreeItem<>("src"),
        new TreeItem<>("resources"));

    TreeItem<String> projB = new TreeItem<>("Project B");
    projB.setExpanded(true);
    TreeItem<String> docs = new TreeItem<>("docs");
    docs.getChildren().addAll(new TreeItem<>("intro.md"), new TreeItem<>("design.md"));
    projB.getChildren().addAll(docs, new TreeItem<>("data"));

    TreeItem<String> misc = new TreeItem<>("Misc");
    misc.getChildren().addAll(new TreeItem<>("notes.txt"), new TreeItem<>("todo.txt"));

    root.getChildren().addAll(projA, projB, misc);
    return root;
  }

  public static void main(String[] args) {
    launch(args);
  }
}