package exemples.s3_qdev_dragdemo2;

import javafx.geometry.Point2D;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;

import java.util.Objects;

public class DndTreeCell extends TreeCell<String> {
  private static final DataFormat FORMAT = new DataFormat("application/x-javafx-tree-dnd");
  private static TreeItem<String> draggedItem;

  private enum DropPos { ABOVE, ON, BELOW }

  public DndTreeCell() {
    setOnDragDetected(this::onDragDetected);
    setOnDragOver(this::onDragOver);
    setOnDragEntered(e -> updateHoverStyle(e));
    setOnDragExited(e -> clearHoverStyle());
    setOnDragDropped(this::onDragDropped);
    setOnDragDone(e -> clearHoverStyle());
  }

  @Override
  protected void updateItem(String item, boolean empty) {
    super.updateItem(item, empty);
    setText(empty ? null : item);
    setGraphic(null);
    if (empty) clearHoverStyle();
  }

  private void onDragDetected(MouseEvent e) {
    if (getTreeItem() == null || getItem() == null) return;
    draggedItem = getTreeItem();
    var db = startDragAndDrop(TransferMode.MOVE);

    ClipboardContent content = new ClipboardContent();
    content.put(FORMAT, getItem());
    db.setContent(content);
    db.setDragView(snapshot(null, null));
    e.consume();
  }

  private void onDragOver(DragEvent e) {
    if (draggedItem == null) return;
    if (getTreeItem() == null || getItem() == null) return;
    if (Objects.equals(draggedItem, getTreeItem())) return;

    if (!e.getDragboard().hasContent(FORMAT)) return;

    if (isDescendantOf(getTreeItem(), draggedItem)) return;

    e.acceptTransferModes(TransferMode.MOVE);
    updateHoverStyle(e);
    e.consume();
  }

  private void onDragDropped(DragEvent e) {
    if (draggedItem == null) return;
    TreeItem<String> target = getTreeItem();
    if (target == null) return;

    DropPos pos = computeDropPos(e);
    boolean success = false;

    TreeItem<String> sourceParent = draggedItem.getParent();
    if (sourceParent == null) return; // do not move root

    switch (pos) {
      case ON -> {
        if (!isDescendantOf(target, draggedItem)) {
          sourceParent.getChildren().remove(draggedItem);
          target.setExpanded(true);
          target.getChildren().add(draggedItem);
          success = true;
        }
      }
      case ABOVE, BELOW -> {
        TreeItem<String> parent = target.getParent();
        if (parent != null && !isDescendantOf(target, draggedItem)) {
          int idx = parent.getChildren().indexOf(target);
          int insertIndex = pos == DropPos.ABOVE ? idx : idx + 1;
          sourceParent.getChildren().remove(draggedItem);
          parent.getChildren().add(insertIndex, draggedItem);
          success = true;
        }
      }
    }

    e.setDropCompleted(success);
    clearHoverStyle();
    draggedItem = null;
    e.consume();
  }

  private void updateHoverStyle(DragEvent e) {
    DropPos pos = computeDropPos(e);
    switch (pos) {
      case ON -> setStyle("-fx-background-color: rgba(44, 135, 255, 0.25);");
      case ABOVE -> setStyle("-fx-border-color: #2c87ff; -fx-border-width: 2 0 0 0;");
      case BELOW -> setStyle("-fx-border-color: #2c87ff; -fx-border-width: 0 0 2 0;");
    }
  }

  private void clearHoverStyle() {
    setStyle("");
  }

  private DropPos computeDropPos(DragEvent e) {
    Point2D p = new Point2D(e.getX(), e.getY());
    double h = getHeight();
    double y = p.getY();
    if (y < h * 0.25) return DropPos.ABOVE;
    if (y > h * 0.75) return DropPos.BELOW;
    return DropPos.ON;
  }

  private boolean isDescendantOf(TreeItem<String> node, TreeItem<String> potentialAncestor) {
    TreeItem<String> p = node;
    while (p != null) {
      if (p == potentialAncestor) return true;
      p = p.getParent();
    }
    return false;
  }
}