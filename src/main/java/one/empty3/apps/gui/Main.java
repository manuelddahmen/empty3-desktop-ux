/*
 *
 *  *
 *  *  * Copyright (c) 2026. Manuel Daniel Dahmen
 *  *  *
 *  *  *
 *  *  *    Copyright 2026 Manuel Daniel Dahmen
 *  *  *
 *  *  *    Licensed under the Apache License, Version 2.0 (the "License");
 *  *  *    you may not use this file except in compliance with the License.
 *  *  *    You may obtain a copy of the License at
 *  *  *
 *  *  *        http://www.apache.org/licenses/LICENSE-2.0
 *  *  *
 *  *  *    Unless required by applicable law or agreed to in writing, software
 *  *  *    distributed under the License is distributed on an "AS IS" BASIS,
 *  *  *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  *  *    See the License for the specific language governing permissions and
 *  *  *    limitations under the License.
 *  *
 *  *
 *
 *
 *
 *  * Created by Manuel D Dahmen 2026
 *
 *
 */

package one.empty3.apps.gui;

import one.empty3.library.*;
import one.empty3.library.core.nurbs.ParametricSurface;
import one.empty3.library.core.script.Loader;
import one.empty3.libs.Color;
import one.empty3.libs.Image;
import org.jdesktop.beansbinding.AutoBinding.UpdateStrategy;
import org.jdesktop.beansbinding.BeanProperty;
import org.jdesktop.beansbinding.BindingGroup;
import org.jdesktop.beansbinding.Bindings;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.SoftBevelBorder;
import java.awt.*;
import java.awt.Dimension;
import java.awt.event.*;
import java.awt.image.RenderedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class Main implements PropertyChangeListener {
    private boolean drawingPointCoords;
    private java.awt.Point click;
    private String toDraw;
    private boolean running = true;
    private boolean refreshXMLactioned;
    private ThreadGraphicalEditor threadGraphicalEditor;
    private boolean selectAndRotate = false;
    private boolean translateR;
    private boolean rotateR;
    private int graphicEditROTATE = 0;
    private int graphicEditMOVE = 1;
    private int graphicEditROTATER = 2;
    private int graphicEditTRANSLATER = 3;
    private int graphicEdit = -1;
    private GraphicalEdit2 graphicalEdit2 = new GraphicalEdit2();
    private one.empty3.apps.gui.MyObservableList<Representable> translate;
    private HashMap<ParametricSurface, Double> U = new HashMap<>();
    private HashMap<ParametricSurface, Double> UV = new HashMap<>();
    private Object threadGrapcalEdition;
    private String jtextfieldU;
    private GraphicalEdit2 loadSave;
    private one.empty3.apps.gui.MeshGEditorThread meshGeditorThread;
    private MeshGraphicalEdit graphicalEditMesh;
    one.empty3.apps.gui.MeshEditorBean meshEditorProps;

    public static void main(String[] args) {
        Main main = new Main();
    }

    public Main() {
        dataModel = new one.empty3.apps.gui.DataModel();
        initComponents();
        getUpdateView().setFF(this);
        getTextureEditor().setMain(this);
        getUpdateView().getzRunner().addPropertyChangeListener(this);
        ThreadDrawingCoords threadDrawingCoords = new ThreadDrawingCoords();
        meshEditorProps = new one.empty3.apps.gui.MeshEditorBean();
        meshEditorProps.setMain(this);
        threadDrawingCoords.start();
        getLoadSave().setMain(this);

        JDialog licence = new JDialog(MainWindow, "Licence");
        JTextArea area = null;
        licence.add(area = new JTextArea("Création d'objets simples\n" +
                "    Copyright (C) 2019-2021  Manuel Dahmen\n" +
                "\n" +
                "    Licensed under the Apache License, Version 2.0 (the \"License\");\n" +
                "    you may not use this file except in compliance with the License.\n" +
                "    You may obtain a copy of the License at\n" +
                "\n" +
                "        http://www.apache.org/licenses/LICENSE-2.0\n" +
                "\n" +
                "    Unless required by applicable law or agreed to in writing, software\n" +
                "    distributed under the License is distributed on an \"AS IS\" BASIS,\n" +
                "    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\n" +
                "    See the License for the specific language governing permissions and\n" +
                "    limitations under the License."));
        licence.pack();
        area.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                licence.setVisible(false);
                licence.dispose();
            }
        });
        licence.setVisible(true);
        running = true;
        graphicalEdit2 = new GraphicalEdit2();
        graphicalEdit2.setActiveGraphicalEdit(false);
        graphicalEdit2.setMain(this);
        threadGraphicalEditor = new ThreadGraphicalEditor(this);
        threadGraphicalEditor.start();
        treeSelIn = new JList(new one.empty3.apps.gui.ListModelSelection(graphicalEdit2.getSelectionIn()));
        treeSelIn.setCellRenderer(new one.empty3.apps.gui.Rendu());
        treeSelOut = new JList(new ListModelSelection(graphicalEdit2.getSelectionOut()));
        treeSelOut.setCellRenderer(new Rendu());
        graphicalEditMesh = new MeshGraphicalEdit(this);
        meshGeditorThread = new one.empty3.apps.gui.MeshGEditorThread(this);
        meshGeditorThread.start();
    }

    private one.empty3.apps.gui.TextureEditor getTextureEditor() {
        return textureEditor1;
    }

    public one.empty3.apps.gui.DataModel getDataModel() {
        return dataModel;
    }

    public void setDataModel(one.empty3.apps.gui.DataModel dataModel) {
        this.dataModel = dataModel;
    }

    public one.empty3.apps.gui.UpdateViewMain getUpdateView() {
        return updateViewMain;
    }

    public void setUpdateView(one.empty3.apps.gui.UpdateViewMain updateView) {
        this.updateViewMain = updateView;
    }

    private one.empty3.apps.gui.DataModel dataModel;

    private void menuItemNewActionPerformed(ActionEvent e) {
        dataModel = new one.empty3.apps.gui.DataModel();
        dataModel.setScene(new Scene());
    }

    private void ScriptPanelPropertyChange(PropertyChangeEvent e) {
    }

    private void menuItemSaveActionPerformed(ActionEvent e) {
        JFileChooser jFileChooser = new JFileChooser(".");
        jFileChooser.setDialogTitle("Save file");
        jFileChooser.setDialogType(JFileChooser.SAVE_DIALOG);
        jFileChooser.showDialog(MainWindow, "Save");
        File selectedFile = jFileChooser.getSelectedFile();
        Scene scene = new Scene();
        try {
            new Loader().saveTxt(selectedFile, scene);
            dataModel = new DataModel();
            dataModel.setScene(scene);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void editorPropertyChange(PropertyChangeEvent e) {
    }

    private void MainWindowKeyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            getUpdateView().getzRunner().setStopCurrentRender(true);
        }
    }

    private void updateViewMouseClicked(MouseEvent e) {
        try {
            Logger.getAnonymousLogger().log(Level.INFO, "" + e.getX());
            Logger.getAnonymousLogger().log(Level.INFO, "" + e.getY());
            Point3D point3D = getUpdateView().getzRunner().getzBuffer().clickAt(
                    (int) e.getX(), (int) e.getY());

            if (point3D == null && point3D.equals(ZBufferImpl.INFINITY)) {
                toDraw = "background(texture)";
            } else {
                String[] ps = new String[3];
                for (int i = 0; i < 3; i++)
                    ps[i] = String.format("%.3f", point3D.get(i));
                toDraw = "p3(" + ps[0] + ", " + ps[1] + ", " + ps[2] + ")";
            }
            click = e.getPoint();
            drawingPointCoords = true;
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    private void buttonSaveRActionPerformed(ActionEvent e) {
        SwingUtilities.invokeLater(new Thread() {

            @Override
            public void run() {
                super.run();
                Integer imageWidth;
                Integer imageHeight;
                try {
                    imageWidth = Integer.parseInt(textFieldXres.getText());
                    imageHeight = Integer.parseInt(textFieldYres.getText());
                } catch (NumberFormatException ex) {
                    imageWidth = -1;
                    imageHeight = -1;
                    Logger.getAnonymousLogger().info("Invalid numbers (must be int>0 => default");
                }
                if (imageHeight <= 0 || imageWidth <= 0) {
                    imageWidth = 1920;
                    imageHeight = 1080;

                }
                ZBufferImpl zBuffer = new ZBufferImpl(imageWidth, imageHeight);
                zBuffer.scene(getDataModel().getScene());
                zBuffer.setDisplayType(updateViewMain.getView().getzDiplayType());
                zBuffer.draw();
                Image image = zBuffer.image();
                try {
                    File file = new File(getDataModel().getNewImageFile());
                    ImageIO.write((RenderedImage) image, "jpg", file);
                    Logger.getAnonymousLogger().info("Image rendered and saved as <a href=" + file.getCanonicalPath() + "\">" + file.getCanonicalPath() + "</a>");
                } catch (IOException e1) {
                    e1.printStackTrace();
                }

            }

        });
    }

    private void checkBoxBindToPreviewActionPerformed(ActionEvent e) {
        if (checkBoxBindToPreview.isSelected()) {
            bindingGroup.bind();
        } else {
            bindingGroup.unbind();
        }
    }

    private void buttonRenderActionPerformed(ActionEvent e) {
        Logger.getAnonymousLogger().info("Nothing here");
    }

    private void tabbedPaneXMLComponentAdded(ContainerEvent e) {
        new Thread() {
            @Override
            public void run() {
                while (isRunning()) {
                    if (isRefreshXMLactioned())
                        try {
                            Scene scene = getDataModel().getScene();
                            StringBuilder stringBuilder = new StringBuilder();
                            scene.xmlRepresentation(getDataModel().getDirectory(false), scene, stringBuilder);

                            textAreaXML.setText(stringBuilder.toString());

                            setRefreshXMLactioned(false);
                        } catch (NullPointerException ex) {
                            ex.printStackTrace();
                        }
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e1) {
                        e1.printStackTrace();
                    }
                }
            }
        }.start();
    }

    public boolean isRunning() {
        return running;
    }

    private void buttonRefreshXMLActionPerformed(ActionEvent e) {
        setRefreshXMLactioned(true);
    }

    private void setRefreshXMLactioned(boolean value) {
        this.refreshXMLactioned = value;
    }

    public boolean isRefreshXMLactioned() {
        return refreshXMLactioned;
    }

    private void checkBoxActiveItemStateChanged(ItemEvent e) {

    }

    private void buttonXMLActionPerformed(ActionEvent e) {
        new Thread(() -> {
            while (isRunning()) {
                if (isRefreshXMLactioned())
                    try {
                        Scene scene = getDataModel().getScene();
                        StringBuilder stringBuilder = new StringBuilder();
                        scene.xmlRepresentation(getDataModel().getDirectory(false), scene, stringBuilder);

                        textAreaXML.setText(stringBuilder.toString());

                        setRefreshXMLactioned(false);
                    } catch (NullPointerException ex) {
                        ex.printStackTrace();
                    }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e1) {
                    e1.printStackTrace();
                }
            }
        }).start();
    }

    private void updateViewMouseDragged(MouseEvent e) {
    }

    private void updateViewMouseMoved(MouseEvent e) {
    }

    private void updateViewMouseWheelMoved(MouseWheelEvent e) {
    }

    public boolean isSelectAndRotate() {
        return getUpdateView().getzRunner().getSelRot();

    }

    private void checkBoxSelRotActionPerformed(ActionEvent e) {
        graphicalEdit2.setActionToPerform(GraphicalEdit2.Action.ROTATE);
        getUpdateView().getzRunner().setSelRot(true);
    }

    private void checkBoxActiveActionPerformed(ActionEvent e) {
        boolean isSelected;
        if (isSelected = ((JCheckBox) e.getSource()).isSelected()) {
            Logger.getAnonymousLogger().log(Level.INFO, "Graphical edition enabled");
        } else {
            if (getGraphicalEdit2() == null) {
                graphicalEdit2 = new GraphicalEdit2();
                graphicalEdit2.setMain(this);
            }
            Logger.getAnonymousLogger().log(Level.INFO, "Graphical edition disabled");
        }
        graphicalEdit2.setActiveGraphicalEdit(isSelected);

    }

    private void radioButton1ActionPerformed(ActionEvent e) {
        this.getGraphicalEdit2().setSelection(((JRadioButton) e.getSource()).isSelected());
        graphicalEdit2.setActionToPerform(GraphicalEdit2.Action.SELECT);
    }

    public GraphicalEdit2 getGraphicalEdit2() {
        return graphicalEdit2;
    }

    public void setGraphicalEdit2(GraphicalEdit2 graphicalEdit2) {
        this.graphicalEdit2 = graphicalEdit2;
    }

    private void checkBoxSelMultipleObjectsActionPerformed(ActionEvent e) {
        graphicalEdit2.setSelectingMultipleObjects(((JCheckBox) e.getSource()).isSelected());

    }

    private void checkBoxSelMultiplePointsActionPerformed(ActionEvent e) {
        graphicalEdit2.setStartSel1(true);
        graphicalEdit2.setSelectArbitraryPointsIn(((JCheckBox) e.getSource()).isSelected());
    }

    private void checkBoxSelArbitraryPointsActionPerformed(ActionEvent e) {
        graphicalEdit2.setSelectArbitraryPointsIn(((JCheckBox) e.getSource()).isSelected());
    }

    private void radioButtonTranslateActionPerformed(ActionEvent e) {
        getMeshEditorProps().setOpType(0);
    }

    private void radioButtonRotateActionPerformed(ActionEvent e) {
        graphicalEdit2.setActionToPerform(GraphicalEdit2.Action.ROTATE);
    }

    private void checkBoxEndSelActionPerformed(ActionEvent e) {
        graphicalEdit2.setEndSel1(((JCheckBox) e.getSource()).isSelected());
    }

    private void buttonDuplicateOnPointsActionPerformed(ActionEvent e) {
        graphicalEdit2.setActionToPerform(((JRadioButton) e.getSource()).isSelected() ? GraphicalEdit2.Action.duplicateOnPoints : null);
    }

    private void buttonDuplicateOnCurveActionPerformed(ActionEvent e) {
        graphicalEdit2.setActionToPerform(((JRadioButton) e.getSource()).isSelected() ? GraphicalEdit2.Action.duplicateOnCurve : null);
    }

    private void buttonDuplicateOnSurfaceActionPerformed(ActionEvent e) {
        graphicalEdit2.setActionToPerform(((JRadioButton) e.getSource()).isSelected() ? GraphicalEdit2.Action.duplicateOnSurface : null);
    }

    private void buttonExtrudeSelActionPerformed(ActionEvent e) {
        graphicalEdit2.setActionToPerform(((JRadioButton) e.getSource()).isSelected() ? GraphicalEdit2.Action.extrude : null);
    }

    private void buttonSelGoActionPerformed(ActionEvent e) {
        graphicalEdit2.performAction();
    }

    private void radioButtonSel1ActionPerformed(ActionEvent e) {
        graphicalEdit2.setActiveSelection(0);

    }

    private void radioButtonSel2ActionPerformed(ActionEvent e) {
        graphicalEdit2.setActiveSelection(1);
    }

    public void setSelectAndRotate(boolean selectAndRotate) {
        this.selectAndRotate = selectAndRotate;
    }

    private void textFieldOnSurfaceUActionPerformed(ActionEvent e) {
        getTreeSelIn().getModel().getElementAt(getTreeSelIn().getSelectedIndex());
    }

    private void textFieldOnSurfaceVActionPerformed(ActionEvent e) {
        getTreeSelIn().getModel().getElementAt(getTreeSelIn().getSelectedIndex());
    }

    private void textFieldOnCurveUActionPerformed(ActionEvent e) {
        getTreeSelIn().getModel().getElementAt(getTreeSelIn().getSelectedIndex());
    }

    private void textField1ActionPerformed(ActionEvent e) {
        getGraphicalEdit2().getSelectionIn().forEach(new Consumer<Representable>() {
            @Override
            public void accept(Representable representable) {

            }
        });
    }

    private void button1ActionPerformed(ActionEvent e) {
    }

    private void toggleButtonTransSelActionPerformed(ActionEvent e) {
        getGraphicalEdit2().setTransSel(((JToggleButton) e.getSource()).isSelected());
    }

    private void toggleButtonRotSelActionPerformed(ActionEvent e) {
        getGraphicalEdit2().setRotSel(((JToggleButton) e.getSource()).isSelected());
    }

    private void tabbedPaneCameraFocusGained(FocusEvent e) {
    }

    public ThreadGraphicalEditor getThreadGrapcalEdition() {
        return threadGraphicalEditor;
    }

    private void createUIComponents() {
    }

    public String getJtextfieldU0() {
        return textFieldU.getText();
    }

    public String getJtextfieldU() {
        return textFieldU0.getText();
    }

    public String getJtextfield0V() {
        return textField0V.getText();
    }

    public JList<Representable> getTreeSelOut() {
        return treeSelOut;
    }

    public REditor getREditor() {
        return editor;
    }

    public one.empty3.apps.gui.LoadSave getLoadSave() {
        return loadSave1;
    }

    public one.empty3.apps.gui.MyObservableList getMyObservableListSelIn() {
        return this.myObservableListSelIn;
    }

    public one.empty3.apps.gui.MyObservableList getMyObservableListSelOut() {
        return this.myObservableListSelOut;
    }

    private void buttonClearSelActionPerformed(ActionEvent e) {
        getGraphicalEdit2().getCurrentSelection().clear();
    }

    public MeshGEditorThread getMeshGEditorThread() {
        return meshGeditorThread;
    }

    public MeshGraphicalEdit getGraphicalEditMesh() {
        return graphicalEditMesh;
    }

    public JList<Representable> getTreeSelIn() {
        return this.treeSelIn;
    }

    private void radioButton5ActionPerformed(ActionEvent e) {
        this.getMeshEditorProps().setOpType(1);
    }

    private void radioButton6ActionPerformed(ActionEvent e) {
        this.getMeshEditorProps().setOpType(2);
    }

    private void checkBoxActive2ActionPerformed(ActionEvent e) {
    }

    private void checkBoxActive2ActionPerformed() {
    }

    private class ThreadDrawingCoords extends Thread {
    }

    private void initComponents() {
        this.MainWindow = new JFrame();
        this.panel6 = new JPanel();
        this.menu1 = new JMenu();
        this.menuItemNew = new JMenuItem();
        this.menuItemLoad = new JMenuItem();
        this.menuItemSave = new JMenuItem();
        this.panel5 = new JSplitPane();
        this.panel4 = new JSplitPane();
        this.editor = new REditor(this, dataModel.getScene());
        this.updateViewMain = new one.empty3.apps.gui.UpdateViewMain();
        this.tabbedPane1 = new JTabbedPane();
        this.textureEditor1 = new one.empty3.apps.gui.TextureEditor();
        this.panel1 = new JPanel();
        this.objectEditorBase1 = new ObjectEditorBase();
        this.panel2 = new JPanel();
        this.labelX = new JLabel();
        this.textFieldXres = new JTextField();
        this.checkBoxBindToPreview = new JCheckBox();
        this.labelY = new JLabel();
        this.textFieldYres = new JTextField();
        this.label3 = new JLabel();
        this.comboBox1 = new JComboBox<>();
        this.buttonRender = new JButton();
        this.buttonSaveR = new JButton();
        this.panel3 = new JPanel();
        this.loadSave1 = new one.empty3.apps.gui.LoadSave();
        this.panel7 = new JPanel();
        this.buttonXML = new JButton();
        this.buttonRefreshXML = new JButton();
        this.scrollPane1 = new JScrollPane();
        this.textAreaXML = new JTextArea();
        this.panel8 = new JPanel();
        this.checkBoxActive = new JCheckBox();
        this.label1 = new JLabel();
        this.radioButtonSel1 = new JRadioButton();
        this.scrollPane2 = new JScrollPane();
        this.treeSelIn = new JList<>();
        this.label2 = new JLabel();
        this.radioButton1 = new JRadioButton();
        this.checkBoxSelMultipleObjects = new JCheckBox();
        this.radioButtonSel2 = new JRadioButton();
        this.buttonDuplicateOnPoints = new JRadioButton();
        this.radioButtonTranslate = new JRadioButton();
        this.checkBoxSelMultiplePoints = new JCheckBox();
        this.buttonDuplicateOnCurve = new JRadioButton();
        this.textFieldU = new JTextField();
        this.label4 = new JLabel();
        this.toggleButtonTransSel = new JToggleButton();
        this.checkBoxSelArbitraryPoints = new JCheckBox();
        this.buttonDuplicateOnSurface = new JRadioButton();
        this.textFieldU0 = new JTextField();
        this.textField0V = new JTextField();
        this.radioButtonRotate = new JRadioButton();
        this.checkBoxEndSel = new JCheckBox();
        this.buttonExtrudeSel = new JRadioButton();
        this.label5 = new JLabel();
        this.toggleButtonRotSel = new JToggleButton();
        this.scrollPane3 = new JScrollPane();
        this.treeSelOut = new JList<>();
        this.buttonClearSel = new JButton();
        this.button1 = new JButton();
        this.panel9 = new JPanel();
        this.panel10 = new JPanel();
        this.panel11 = new JPanel();
        this.panel12 = new JPanel();
        this.label6 = new JLabel();
        this.meshType = new JComboBox<>();
        this.panelMeshEdit = new JPanel();
        this.checkBoxActive2 = new JCheckBox();
        this.scrollPane6 = new JScrollPane();
        this.list2 = new JList();
        this.scrollPane4 = new JScrollPane();
        this.list1 = new JList();
        this.radioButton4 = new JRadioButton();
        this.radioButton5 = new JRadioButton();
        this.radioButton6 = new JRadioButton();
        this.label7 = new JLabel();
        this.spinnerX = new JSpinner();
        this.label13 = new JLabel();
        this.textFieldRowI = new JTextField();
        this.label11 = new JLabel();
        this.spinnerU = new JSpinner();
        this.label9 = new JLabel();
        this.spinnerY = new JSpinner();
        this.label8 = new JLabel();
        this.textFieldRowJ = new JTextField();
        this.label12 = new JLabel();
        this.spinnerV = new JSpinner();
        this.label10 = new JLabel();
        this.spinnerZ = new JSpinner();
        this.button2 = new JButton();
        this.button3 = new JButton();
        this.texturesDrawEditMapOnObjectPart1 = new one.empty3.apps.gui.TexturesDrawEditMapOnObjectPart();
        this.myObservableListSelIn = new one.empty3.apps.gui.MyObservableList();
        this.myObservableListSelOut = new one.empty3.apps.gui.MyObservableList();

        //======== MainWindow ========
        {
            this.MainWindow.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            this.MainWindow.setBackground(new Color(Lumiere.getIntFromInts(204, 255, 255)));
            this.MainWindow.setModalExclusionType(Dialog.ModalExclusionType.APPLICATION_EXCLUDE);
            this.MainWindow.setMinimumSize(new Dimension(1000, 400));
            java.net.URL iconUrl = getClass().getResource("/one/empty3/library/mite.png");
            if (iconUrl != null) {
                this.MainWindow.setIconImage(new ImageIcon(iconUrl).getImage());
            }
            this.MainWindow.addPropertyChangeListener("fieldFunctionsPropertyChanged", e -> ScriptPanelPropertyChange(e));
            this.MainWindow.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    MainWindowKeyPressed(e);
                }
            });
            var MainWindowContentPane = this.MainWindow.getContentPane();
            MainWindowContentPane.setLayout(new BorderLayout());

            //======== panel6 ========
            {
                this.panel6.setLayout(new BorderLayout());

                //======== menu1 ========
                {
                    //---- menuItemNew ----
                    this.menuItemNew.addActionListener(e -> {
                        menuItemNewActionPerformed(e);
                        menuItemNewActionPerformed(e);
                    });
                    this.menu1.add(this.menuItemNew);

                    //---- menuItemLoad ----
                    this.menu1.add(this.menuItemLoad);

                    //---- menuItemSave ----
                    this.menuItemSave.addActionListener(e -> menuItemSaveActionPerformed(e));
                    this.menu1.add(this.menuItemSave);
                }
                JMenuBar mainMenuBar = new JMenuBar();
                mainMenuBar.add(this.menu1);
                this.MainWindow.setJMenuBar(mainMenuBar);

                //======== panel5 ========
                {
                    this.panel5.setOrientation(JSplitPane.VERTICAL_SPLIT);
                    this.panel5.setResizeWeight(0.6);

                    //======== panel4 ========
                    {
                        this.panel4.setResizeWeight(0.5);

                        //---- editor ----
                        this.editor.addPropertyChangeListener(e -> editorPropertyChange(e));
                        this.panel4.setLeftComponent(this.editor);

                        //---- updateViewMain ----
                        this.updateViewMain.setBackground(new Color(Lumiere.getIntFromInts(204, 255, 204)));
                        this.updateViewMain.setMinimumSize(new Dimension(400, 400));
                        this.updateViewMain.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseClicked(MouseEvent e) {
                                updateViewMouseClicked(e);
                                updateViewMouseClicked(e);
                            }
                        });
                        this.updateViewMain.addMouseMotionListener(new MouseMotionAdapter() {
                            @Override
                            public void mouseDragged(MouseEvent e) {
                                updateViewMouseDragged(e);
                            }

                            @Override
                            public void mouseMoved(MouseEvent e) {
                                updateViewMouseMoved(e);
                            }
                        });
                        this.updateViewMain.addMouseWheelListener(e -> updateViewMouseWheelMoved(e));
                        this.panel4.setRightComponent(this.updateViewMain);
                    }
                    this.panel5.setTopComponent(this.panel4);

                    //======== tabbedPane1 ========
                    {
                        this.tabbedPane1.setMinimumSize(new Dimension(400, 300));
                        this.tabbedPane1.addContainerListener(new ContainerAdapter() {
                            @Override
                            public void componentAdded(ContainerEvent e) {
                                tabbedPaneXMLComponentAdded(e);
                            }
                        });
                        this.tabbedPane1.addFocusListener(new FocusAdapter() {
                            @Override
                            public void focusGained(FocusEvent e) {
                                tabbedPaneCameraFocusGained(e);
                            }
                        });

                        //---- textureEditor1 ----
                        this.textureEditor1.setMinimumSize(new Dimension(400, 300));
                        this.tabbedPane1.addTab("Textures", this.textureEditor1);

                        //======== panel1 ========
                        {
                            this.panel1.setLayout(new BorderLayout());
                            this.panel1.add(this.objectEditorBase1, BorderLayout.CENTER);
                        }
                        this.tabbedPane1.addTab("Position", this.panel1);

                        //======== panel2 ========
                        {
                            this.panel2.setLayout(new GridBagLayout());

                            //---- labelX ----
                            this.panel2.add(this.labelX, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));
                            this.panel2.add(this.textFieldXres, new GridBagConstraints(1, 0, 1, 1, 1.0, 0.0,
                                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                            //---- checkBoxBindToPreview ----
                            this.checkBoxBindToPreview.setSelected(true);
                            this.checkBoxBindToPreview.addActionListener(e -> checkBoxBindToPreviewActionPerformed(e));
                            this.panel2.add(this.checkBoxBindToPreview, new GridBagConstraints(2, 0, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                            //---- labelY ----
                            this.panel2.add(this.labelY, new GridBagConstraints(0, 1, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));
                            this.panel2.add(this.textFieldYres, new GridBagConstraints(1, 1, 1, 1, 1.0, 0.0,
                                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                            //---- label3 ----
                            this.panel2.add(this.label3, new GridBagConstraints(0, 2, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                            //---- comboBox1 ----
                            this.comboBox1.setModel(new DefaultComboBoxModel<>(new String[]{
                                    "DISPLAY_ALL",
                                    "SURFACE_DISPLAY_TEXT_QUADS",
                                    "SURFACE_DISPLAY_TEXT_TRI",
                                    "SURFACE_DISPLAY_COL_QUADS",
                                    "SURFACE_DISPLAY_COL_TRI",
                                    "SURFACE_DISPLAY_LINES",
                                    "SURFACE_DISPLAY_POINTS"
                            }));
                            this.panel2.add(this.comboBox1, new GridBagConstraints(1, 2, 1, 1, 1.0, 0.0,
                                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                            //---- buttonRender ----
                            this.buttonRender.addActionListener(e -> buttonRenderActionPerformed(e));
                            this.panel2.add(this.buttonRender, new GridBagConstraints(0, 3, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                            //---- buttonSaveR ----
                            this.buttonSaveR.addActionListener(e -> buttonSaveRActionPerformed(e));
                            this.panel2.add(this.buttonSaveR, new GridBagConstraints(1, 3, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));
                        }
                        this.tabbedPane1.addTab("Rendu", this.panel2);

                        //======== panel3 ========
                        {
                            this.panel3.setLayout(new BorderLayout());
                            this.panel3.add(this.loadSave1, BorderLayout.CENTER);
                        }
                        this.tabbedPane1.addTab("LOad/save/export", this.panel3);

                        //======== panel7 ========
                        {
                            this.panel7.setLayout(new BorderLayout(4, 4));
                            JPanel xmlTopPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));

                            //---- buttonXML ----
                            this.buttonXML.addActionListener(e -> {
                                buttonXMLActionPerformed(e);
                                buttonXMLActionPerformed(e);
                            });
                            xmlTopPanel.add(this.buttonXML);

                            //---- buttonRefreshXML ----
                            this.buttonRefreshXML.addActionListener(e -> buttonRefreshXMLActionPerformed(e));
                            xmlTopPanel.add(this.buttonRefreshXML);

                            this.panel7.add(xmlTopPanel, BorderLayout.NORTH);

                            //======== scrollPane1 ========
                            {
                                //---- textAreaXML ----
                                this.textAreaXML.setLineWrap(true);
                                this.textAreaXML.setTabSize(4);
                                this.textAreaXML.setWrapStyleWord(true);
                                this.scrollPane1.setViewportView(this.textAreaXML);
                            }
                            this.panel7.add(this.scrollPane1, BorderLayout.CENTER);
                        }
                        this.tabbedPane1.addTab("XML", this.panel7);

                        //======== panel8 ========
                        {
                            this.panel8.setLayout(new GridBagLayout());

                            //---- checkBoxActive ----
                            this.checkBoxActive.setBorder(new SoftBevelBorder(SoftBevelBorder.LOWERED));
                            this.checkBoxActive.setBorderPainted(true);
                            this.checkBoxActive.addActionListener(e -> {
                                checkBoxActiveActionPerformed(e);
                                checkBoxActiveActionPerformed(e);
                                checkBoxActiveActionPerformed(e);
                                checkBoxActiveActionPerformed(e);
                                checkBoxActiveActionPerformed(e);
                            });
                            this.panel8.add(this.checkBoxActive, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- label1 ----
                            this.panel8.add(this.label1, new GridBagConstraints(1, 0, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- radioButtonSel1 ----
                            this.radioButtonSel1.setSelected(true);
                            this.radioButtonSel1.addActionListener(e -> {
                                radioButtonSel1ActionPerformed(e);
                                radioButtonSel1ActionPerformed(e);
                            });
                            this.panel8.add(this.radioButtonSel1, new GridBagConstraints(2, 0, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //======== scrollPane2 ========
                            {
                                //---- treeSelIn ----
                                this.treeSelIn.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                                this.scrollPane2.setViewportView(this.treeSelIn);
                            }
                            this.panel8.add(this.scrollPane2, new GridBagConstraints(3, 0, 1, 4, 1.0, 0.5,
                                    GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                            //---- label2 ----
                            this.panel8.add(this.label2, new GridBagConstraints(4, 0, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- radioButton1 ----
                            this.radioButton1.setSelected(true);
                            this.radioButton1.addActionListener(e -> {
                                radioButton1ActionPerformed(e);
                                radioButton1ActionPerformed(e);
                            });
                            this.panel8.add(this.radioButton1, new GridBagConstraints(0, 1, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- checkBoxSelMultipleObjects ----
                            this.checkBoxSelMultipleObjects.addActionListener(e -> {
                                checkBoxSelMultipleObjectsActionPerformed(e);
                                checkBoxSelMultipleObjectsActionPerformed(e);
                                checkBoxSelMultipleObjectsActionPerformed(e);
                                checkBoxSelMultipleObjectsActionPerformed(e);
                            });
                            this.panel8.add(this.checkBoxSelMultipleObjects, new GridBagConstraints(1, 1, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- radioButtonSel2 ----
                            this.radioButtonSel2.addActionListener(e -> {
                                radioButtonSel2ActionPerformed(e);
                                radioButtonSel2ActionPerformed(e);
                                radioButtonSel2ActionPerformed(e);
                                radioButtonSel2ActionPerformed(e);
                            });
                            this.panel8.add(this.radioButtonSel2, new GridBagConstraints(2, 1, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- buttonDuplicateOnPoints ----
                            this.buttonDuplicateOnPoints.addActionListener(e -> {
                                buttonDuplicateOnPointsActionPerformed(e);
                                buttonDuplicateOnPointsActionPerformed(e);
                            });
                            this.panel8.add(this.buttonDuplicateOnPoints, new GridBagConstraints(4, 1, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- radioButtonTranslate ----
                            this.radioButtonTranslate.addActionListener(e -> {
                                radioButtonTranslateActionPerformed(e);
                                radioButtonTranslateActionPerformed(e);
                                radioButtonTranslateActionPerformed(e);
                                radioButtonTranslateActionPerformed(e);
                            });
                            this.panel8.add(this.radioButtonTranslate, new GridBagConstraints(0, 2, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- checkBoxSelMultiplePoints ----
                            this.checkBoxSelMultiplePoints.setActionCommand("Select multiple points");
                            this.checkBoxSelMultiplePoints.addActionListener(e -> checkBoxSelMultiplePointsActionPerformed(e));
                            this.panel8.add(this.checkBoxSelMultiplePoints, new GridBagConstraints(1, 2, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- buttonDuplicateOnCurve ----
                            this.buttonDuplicateOnCurve.addActionListener(e -> {
                                buttonDuplicateOnCurveActionPerformed(e);
                                buttonDuplicateOnCurveActionPerformed(e);
                            });
                            this.panel8.add(this.buttonDuplicateOnCurve, new GridBagConstraints(4, 2, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- textFieldU ----
                            this.textFieldU.setToolTipText("u");
                            this.textFieldU.setText("0.0");
                            this.textFieldU.addActionListener(e -> {
                                textFieldOnCurveUActionPerformed(e);
                                textField1ActionPerformed(e);
                            });
                            this.panel8.add(this.textFieldU, new GridBagConstraints(5, 2, 1, 1, 0.5, 0.0,
                                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- label4 & toggleButtonTransSel ----
                            this.toggleButtonTransSel.addActionListener(e -> toggleButtonTransSelActionPerformed(e));
                            JPanel transSelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
                            transSelPanel.add(this.label4);
                            transSelPanel.add(this.toggleButtonTransSel);
                            this.panel8.add(transSelPanel, new GridBagConstraints(0, 3, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- checkBoxSelArbitraryPoints ----
                            this.checkBoxSelArbitraryPoints.addActionListener(e -> checkBoxSelArbitraryPointsActionPerformed(e));
                            this.panel8.add(this.checkBoxSelArbitraryPoints, new GridBagConstraints(1, 3, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- buttonDuplicateOnSurface ----
                            this.buttonDuplicateOnSurface.addActionListener(e -> buttonDuplicateOnSurfaceActionPerformed(e));
                            this.panel8.add(this.buttonDuplicateOnSurface, new GridBagConstraints(4, 3, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- textFieldU0 ----
                            this.textFieldU0.setToolTipText("u");
                            this.textFieldU0.setText("0.0");
                            this.textFieldU0.addActionListener(e -> textFieldOnSurfaceUActionPerformed(e));
                            this.panel8.add(this.textFieldU0, new GridBagConstraints(5, 3, 1, 1, 0.5, 0.0,
                                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- textField0V ----
                            this.textField0V.setToolTipText("v");
                            this.textField0V.setText("0.0");
                            this.textField0V.addActionListener(e -> textFieldOnSurfaceVActionPerformed(e));
                            this.panel8.add(this.textField0V, new GridBagConstraints(6, 3, 1, 1, 0.5, 0.0,
                                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- radioButtonRotate ----
                            this.radioButtonRotate.addActionListener(e -> {
                                radioButtonRotateActionPerformed(e);
                                radioButtonRotateActionPerformed(e);
                            });
                            this.panel8.add(this.radioButtonRotate, new GridBagConstraints(0, 4, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- checkBoxEndSel ----
                            this.checkBoxEndSel.addActionListener(e -> checkBoxEndSelActionPerformed(e));
                            this.panel8.add(this.checkBoxEndSel, new GridBagConstraints(1, 4, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- buttonExtrudeSel ----
                            this.buttonExtrudeSel.addActionListener(e -> buttonExtrudeSelActionPerformed(e));
                            this.panel8.add(this.buttonExtrudeSel, new GridBagConstraints(4, 4, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- label5 & toggleButtonRotSel ----
                            this.toggleButtonRotSel.addActionListener(e -> toggleButtonRotSelActionPerformed(e));
                            JPanel rotSelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
                            rotSelPanel.add(this.label5);
                            rotSelPanel.add(this.toggleButtonRotSel);
                            this.panel8.add(rotSelPanel, new GridBagConstraints(0, 5, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //======== scrollPane3 ========
                            {
                                //---- treeSelOut ----
                                this.treeSelOut.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                                this.scrollPane3.setViewportView(this.treeSelOut);
                            }
                            this.panel8.add(this.scrollPane3, new GridBagConstraints(3, 5, 1, 3, 1.0, 0.5,
                                    GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                            //---- buttonClearSel ----
                            this.buttonClearSel.addActionListener(e -> buttonClearSelActionPerformed(e));
                            this.panel8.add(this.buttonClearSel, new GridBagConstraints(0, 6, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                            //---- button1 ----
                            this.button1.addActionListener(e -> buttonSelGoActionPerformed(e));
                            this.panel8.add(this.button1, new GridBagConstraints(4, 7, 1, 1, 0.0, 0.0,
                                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));
                        }
                        this.tabbedPane1.addTab("Modify", this.panel8);

                        //======== panel9 ========
                        {
                            this.panel9.setLayout(new BorderLayout());
                        }
                        this.tabbedPane1.addTab("Copy/PasteTranslate/Rotate", this.panel9);

                        //======== panel10 ========
                        {
                            this.panel10.setLayout(new BorderLayout());
                        }
                        this.tabbedPane1.addTab("Copy/Paste on Object", this.panel10);

                        //======== panel11 ========
                        {
                            this.panel11.setLayout(new BorderLayout());
                        }
                        this.tabbedPane1.addTab("Camera move & orientation", this.panel11);

                        //======== panel12 ========
                        {
                            this.panel12.setLayout(new BorderLayout(4, 4));

                            JPanel meshTopPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
                            meshTopPanel.add(this.label6);

                            //---- meshType ----
                            this.meshType.setModel(new DefaultComboBoxModel<>(new String[]{
                                    "Parametric Surface",
                                    "Sphere",
                                    "Cube",
                                    "Plane"
                            }));
                            meshTopPanel.add(this.meshType);
                            this.panel12.add(meshTopPanel, BorderLayout.NORTH);

                            //======== panelMeshEdit ========
                            {
                                this.panelMeshEdit.setLayout(new GridBagLayout());

                                //---- checkBoxActive2 ----
                                this.checkBoxActive2.setBorder(new SoftBevelBorder(SoftBevelBorder.LOWERED));
                                this.checkBoxActive2.setBorderPainted(true);
                                this.checkBoxActive2.addActionListener(e -> {
                                    checkBoxActiveActionPerformed(e);
                                    checkBoxActiveActionPerformed(e);
                                    checkBoxActiveActionPerformed(e);
                                    checkBoxActiveActionPerformed(e);
                                    checkBoxActiveActionPerformed(e);
                                    checkBoxActive2ActionPerformed(e);
                                    checkBoxActive2ActionPerformed(e);
                                    checkBoxActive2ActionPerformed();
                                    checkBoxActive2ActionPerformed(e);
                                });
                                this.panelMeshEdit.add(this.checkBoxActive2, new GridBagConstraints(0, 0, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //======== scrollPane6 ========
                                {
                                    this.scrollPane6.setViewportView(this.list2);
                                }
                                this.panelMeshEdit.add(this.scrollPane6, new GridBagConstraints(1, 0, 1, 3, 0.33, 0.4,
                                        GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                                //======== scrollPane4 ========
                                {
                                    this.scrollPane4.setViewportView(this.list1);
                                }
                                this.panelMeshEdit.add(this.scrollPane4, new GridBagConstraints(2, 0, 1, 3, 0.33, 0.4,
                                        GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                                //---- radioButton4 ----
                                this.radioButton4.setSelected(true);
                                this.radioButton4.addActionListener(e -> radioButtonTranslateActionPerformed(e));
                                this.panelMeshEdit.add(this.radioButton4, new GridBagConstraints(0, 3, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- radioButton5 ----
                                this.radioButton5.addActionListener(e -> radioButton5ActionPerformed(e));
                                this.panelMeshEdit.add(this.radioButton5, new GridBagConstraints(1, 3, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- radioButton6 ----
                                this.radioButton6.addActionListener(e -> radioButton6ActionPerformed(e));
                                this.panelMeshEdit.add(this.radioButton6, new GridBagConstraints(2, 3, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- label7 & spinnerX ----
                                JPanel cell05 = new JPanel(new BorderLayout(4, 0));
                                cell05.add(this.label7, BorderLayout.WEST);
                                cell05.add(this.spinnerX, BorderLayout.CENTER);
                                this.panelMeshEdit.add(cell05, new GridBagConstraints(0, 5, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- label13 & textFieldRowI ----
                                JPanel cell15 = new JPanel(new BorderLayout(4, 0));
                                cell15.add(this.label13, BorderLayout.WEST);
                                cell15.add(this.textFieldRowI, BorderLayout.CENTER);
                                this.panelMeshEdit.add(cell15, new GridBagConstraints(1, 5, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- label11 & spinnerU ----
                                JPanel cell25 = new JPanel(new BorderLayout(4, 0));
                                cell25.add(this.label11, BorderLayout.WEST);
                                cell25.add(this.spinnerU, BorderLayout.CENTER);
                                this.panelMeshEdit.add(cell25, new GridBagConstraints(2, 5, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- label9 & spinnerY ----
                                JPanel cell06 = new JPanel(new BorderLayout(4, 0));
                                cell06.add(this.label9, BorderLayout.WEST);
                                cell06.add(this.spinnerY, BorderLayout.CENTER);
                                this.panelMeshEdit.add(cell06, new GridBagConstraints(0, 6, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- label8 & textFieldRowJ ----
                                JPanel cell16 = new JPanel(new BorderLayout(4, 0));
                                cell16.add(this.label8, BorderLayout.WEST);
                                cell16.add(this.textFieldRowJ, BorderLayout.CENTER);
                                this.panelMeshEdit.add(cell16, new GridBagConstraints(1, 6, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- label12 & spinnerV ----
                                JPanel cell26 = new JPanel(new BorderLayout(4, 0));
                                cell26.add(this.label12, BorderLayout.WEST);
                                cell26.add(this.spinnerV, BorderLayout.CENTER);
                                this.panelMeshEdit.add(cell26, new GridBagConstraints(2, 6, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- label10 & spinnerZ ----
                                JPanel cell07 = new JPanel(new BorderLayout(4, 0));
                                cell07.add(this.label10, BorderLayout.WEST);
                                cell07.add(this.spinnerZ, BorderLayout.CENTER);
                                this.panelMeshEdit.add(cell07, new GridBagConstraints(0, 7, 1, 1, 0.33, 0.0,
                                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                                //---- button2 & button3 ----
                                JPanel meshBtnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
                                meshBtnBar.add(this.button2);
                                meshBtnBar.add(this.button3);
                                this.panelMeshEdit.add(meshBtnBar, new GridBagConstraints(0, 8, 3, 1, 1.0, 0.0,
                                        GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(4, 2, 2, 2), 0, 0));
                            }
                            this.panel12.add(this.panelMeshEdit, BorderLayout.CENTER);
                        }
                        this.tabbedPane1.addTab("Mesh", this.panel12);
                        this.tabbedPane1.addTab("map edit draw", this.texturesDrawEditMapOnObjectPart1);
                    }
                    this.panel5.setBottomComponent(this.tabbedPane1);
                }
                this.panel6.add(this.panel5, BorderLayout.CENTER);
            }
            MainWindowContentPane.add(this.panel6, BorderLayout.CENTER);

            initComponentsI18n();
            GuiI18nSettings.attachSettingsMenu(this.MainWindow, this::initComponentsI18n);

            this.MainWindow.setSize(1620, 1085);
            this.MainWindow.setLocationRelativeTo(this.MainWindow.getOwner());
            this.MainWindow.setVisible(true);
        }

        //---- buttonGroup3 ----
        var buttonGroup3 = new ButtonGroup();
        buttonGroup3.add(this.radioButtonSel1);
        buttonGroup3.add(this.radioButtonSel2);

        //---- buttonGroup1 ----
        var buttonGroup1 = new ButtonGroup();
        buttonGroup1.add(this.radioButton1);
        buttonGroup1.add(this.radioButtonTranslate);
        buttonGroup1.add(this.radioButtonRotate);
        buttonGroup1.add(this.radioButton4);
        buttonGroup1.add(this.radioButton5);
        buttonGroup1.add(this.radioButton6);

        //---- buttonGroup2 ----
        var buttonGroup2 = new ButtonGroup();
        buttonGroup2.add(this.buttonDuplicateOnPoints);
        buttonGroup2.add(this.buttonDuplicateOnCurve);
        buttonGroup2.add(this.buttonDuplicateOnSurface);
        buttonGroup2.add(this.buttonExtrudeSel);

        //---- bindings ----
        this.bindingGroup = new BindingGroup();
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("width"),
                this.textFieldXres, BeanProperty.create("text_ON_ACTION_OR_FOCUS_LOST")));
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("height"),
                this.textFieldYres, BeanProperty.create("text_ON_ACTION_OR_FOCUS_LOST")));
        {
            var binding = Bindings.createAutoBinding(UpdateStrategy.READ,
                    this.comboBox1, BeanProperty.create("selectedIndex"),
                    this.updateViewMain, BeanProperty.create("view.zDiplayType"));
            binding.setSourceNullValue(0);
            binding.setSourceUnreadableValue(0);
            binding.setTargetNullValue(0);
            this.bindingGroup.addBinding(binding);
            binding.bind();
        }
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("view.meshEditorBean.activateMarkers"),
                this.checkBoxActive2, BeanProperty.create("selected")));
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("zRunner.main.meshEditorProps.meshType"),
                this.meshType, BeanProperty.create("selectedItem")));
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("view.meshEditorBean.translateOnSu"),
                this.spinnerU, BeanProperty.create("value")));
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("view.meshEditorBean.translateOnSv"),
                this.spinnerV, BeanProperty.create("value")));
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("view.meshEditorBean.inSelection"),
                this.list1, BeanProperty.create("selectedElements")));
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("view.meshEditorBean.actionOk"),
                this.button2, BeanProperty.create("selected")));
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("view.meshEditorBean.opType"),
                this.radioButton5, BeanProperty.create("selected")));
        this.bindingGroup.addBinding(Bindings.createAutoBinding(UpdateStrategy.READ_WRITE,
                this.updateViewMain, BeanProperty.create("view.opType"),
                this.radioButton4, BeanProperty.create("selected")));
        this.bindingGroup.bind();
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle("one.empty3.apps.gui.gui");
        this.MainWindow.setTitle(GuiI18nSettings.getString(bundle, "Main.MainWindow.title", "Empty3"));
        this.menu1.setText(GuiI18nSettings.getString(bundle, "Main.menu1.text", "File"));
        this.menuItemNew.setText(GuiI18nSettings.getString(bundle, "Main.menuItemNew.text", "New"));
        this.menuItemLoad.setText(GuiI18nSettings.getString(bundle, "Main.menuItemLoad.text", "Load"));
        this.menuItemSave.setText(GuiI18nSettings.getString(bundle, "Main.menuItemSave.text", "Save"));
        this.labelX.setText(GuiI18nSettings.getString(bundle, "Main.labelX.text", "res.x"));
        this.checkBoxBindToPreview.setText(GuiI18nSettings.getString(bundle, "Main.checkBoxBindToPreview.text", "Binds to preview"));
        this.labelY.setText(GuiI18nSettings.getString(bundle, "Main.labelY.text", "res.y"));
        this.label3.setText(GuiI18nSettings.getString(bundle, "Main.label3.text", "Rendering type"));
        this.buttonRender.setText(GuiI18nSettings.getString(bundle, "Main.buttonRender.text", "Render"));
        this.buttonSaveR.setText(GuiI18nSettings.getString(bundle, "Main.buttonSaveR.text", "Save"));
        this.buttonXML.setText(GuiI18nSettings.getString(bundle, "Main.buttonXML.text", "Open"));
        this.buttonRefreshXML.setText(GuiI18nSettings.getString(bundle, "Main.buttonRefreshXML.text", "Refresh"));
        this.checkBoxActive.setText(GuiI18nSettings.getString(bundle, "Main.checkBoxActive.text", "Active graphical markers"));
        this.label1.setText(GuiI18nSettings.getString(bundle, "Main.label1.text", "Selections (1 & 2) options "));
        this.radioButtonSel1.setText(GuiI18nSettings.getString(bundle, "Main.radioButtonSel1.text", "Selection 1 (IN)"));
        this.label2.setText(GuiI18nSettings.getString(bundle, "Main.label2.text", "Duplicate"));
        this.radioButton1.setText(GuiI18nSettings.getString(bundle, "Main.radioButton1.text", "Selection"));
        this.checkBoxSelMultipleObjects.setText(GuiI18nSettings.getString(bundle, "Main.checkBoxSelMultipleObjects.text", "Selection Multiple objects"));
        this.radioButtonSel2.setText(GuiI18nSettings.getString(bundle, "Main.radioButtonSel2.text", "Selection 2 (OUT)"));
        this.buttonDuplicateOnPoints.setText(GuiI18nSettings.getString(bundle, "Main.buttonDuplicateOnPoints.text", "Duplicate object on p"));
        this.radioButtonTranslate.setText(GuiI18nSettings.getString(bundle, "Main.radioButtonTranslate.text", "Translate"));
        this.checkBoxSelMultiplePoints.setText(GuiI18nSettings.getString(bundle, "Main.checkBoxSelMultiplePoints.text", "Select multiple (?)"));
        this.buttonDuplicateOnCurve.setText(GuiI18nSettings.getString(bundle, "Main.buttonDuplicateOnCurve.text", "on curve"));
        this.label4.setText(GuiI18nSettings.getString(bundle, "Main.label4.text", "Translate all selection"));
        this.toggleButtonTransSel.setText(GuiI18nSettings.getString(bundle, "Main.toggleButtonTransSel.text", "Yes or no"));
        this.checkBoxSelArbitraryPoints.setText(GuiI18nSettings.getString(bundle, "Main.checkBoxSelArbitraryPoints.text", "Select arb points"));
        this.buttonDuplicateOnSurface.setText(GuiI18nSettings.getString(bundle, "Main.buttonDuplicateOnSurface.text", "on surface"));
        this.radioButtonRotate.setText(GuiI18nSettings.getString(bundle, "Main.radioButtonRotate.text", "Rotate"));
        this.checkBoxEndSel.setText(GuiI18nSettings.getString(bundle, "Main.checkBoxEndSel.text", "End selection (?)"));
        this.buttonExtrudeSel.setText(GuiI18nSettings.getString(bundle, "Main.buttonExtrudeSel.text", "Extrude selection"));
        this.label5.setText(GuiI18nSettings.getString(bundle, "Main.label5.text", "Rotate all selection"));
        this.toggleButtonRotSel.setText(GuiI18nSettings.getString(bundle, "Main.toggleButtonRotSel.text", "Yes or no"));
        this.buttonClearSel.setText(GuiI18nSettings.getString(bundle, "Main.buttonClearSel.text", "Clear selection"));
        this.button1.setText(GuiI18nSettings.getString(bundle, "Main.button1.text", "GO"));
        this.label6.setText(GuiI18nSettings.getString(bundle, "Main.label6.text", "New mesh"));
        this.checkBoxActive2.setText(GuiI18nSettings.getString(bundle, "Main.checkBoxActive2.text", "Active graphical markers"));
        this.radioButton4.setText(GuiI18nSettings.getString(bundle, "Main.radioButton4.text", "Translate selection"));
        this.radioButton5.setText(GuiI18nSettings.getString(bundle, "Main.radioButton5.text", "Create new row"));
        this.radioButton6.setText(GuiI18nSettings.getString(bundle, "Main.radioButton6.text", "Translate p on S"));
        this.label7.setText(GuiI18nSettings.getString(bundle, "Main.label7.text", "Translate new point X"));
        this.label13.setText(GuiI18nSettings.getString(bundle, "Main.label13.text", "new point or row"));
        this.label11.setText(GuiI18nSettings.getString(bundle, "Main.label11.text", "Translate u of p"));
        this.label9.setText(GuiI18nSettings.getString(bundle, "Main.label9.text", "Translate new point Y"));
        this.label8.setText(GuiI18nSettings.getString(bundle, "Main.label8.text", "new point or col"));
        this.label12.setText(GuiI18nSettings.getString(bundle, "Main.label12.text", "translate v of p"));
        this.label10.setText(GuiI18nSettings.getString(bundle, "Main.label10.text", "translate new point Z"));
        this.button2.setText(GuiI18nSettings.getString(bundle, "Main.button2.text", "Ok"));
        this.button3.setText(GuiI18nSettings.getString(bundle, "Main.button3.text", "Cancel"));
        if (this.tabbedPane1.getTabCount() >= 11) {
            this.tabbedPane1.setTitleAt(0, GuiI18nSettings.getString(bundle, "Main.tab.textures", "Textures"));
            this.tabbedPane1.setTitleAt(1, GuiI18nSettings.getString(bundle, "Main.tab.position", "Position"));
            this.tabbedPane1.setTitleAt(2, GuiI18nSettings.getString(bundle, "Main.tab.rendu", "Render"));
            this.tabbedPane1.setTitleAt(3, GuiI18nSettings.getString(bundle, "Main.tab.loadSave", "Load/save/export"));
            this.tabbedPane1.setTitleAt(4, GuiI18nSettings.getString(bundle, "Main.tab.xml", "XML"));
            this.tabbedPane1.setTitleAt(5, GuiI18nSettings.getString(bundle, "Main.tab.modify", "Modify"));
            this.tabbedPane1.setTitleAt(6, GuiI18nSettings.getString(bundle, "Main.tab.copyPasteTR", "Copy/PasteTranslate/Rotate"));
            this.tabbedPane1.setTitleAt(7, GuiI18nSettings.getString(bundle, "Main.tab.copyPasteObj", "Copy/Paste on Object"));
            this.tabbedPane1.setTitleAt(8, GuiI18nSettings.getString(bundle, "Main.tab.camera", "Camera move & orientation"));
            this.tabbedPane1.setTitleAt(9, GuiI18nSettings.getString(bundle, "Main.tab.mesh", "Mesh"));
            this.tabbedPane1.setTitleAt(10, GuiI18nSettings.getString(bundle, "Main.tab.mapEditDraw", "map edit draw"));
        }
    }

    private void initComponentBindings() {
    }

    private JFrame MainWindow;
    private JPanel panel6;
    private JMenu menu1;
    private JMenuItem menuItemNew;
    private JMenuItem menuItemLoad;
    private JMenuItem menuItemSave;
    private JSplitPane panel5;
    private JSplitPane panel4;
    private REditor editor;
    private UpdateViewMain updateViewMain;
    private JTabbedPane tabbedPane1;
    private TextureEditor textureEditor1;
    private JPanel panel1;
    private ObjectEditorBase objectEditorBase1;
    private JPanel panel2;
    private JLabel labelX;
    private JTextField textFieldXres;
    private JCheckBox checkBoxBindToPreview;
    private JLabel labelY;
    private JTextField textFieldYres;
    private JLabel label3;
    private JComboBox<String> comboBox1;
    private JButton buttonRender;
    private JButton buttonSaveR;
    private JPanel panel3;
    private LoadSave loadSave1;
    private JPanel panel7;
    private JButton buttonXML;
    private JButton buttonRefreshXML;
    private JScrollPane scrollPane1;
    private JTextArea textAreaXML;
    private JPanel panel8;
    private JCheckBox checkBoxActive;
    private JLabel label1;
    private JRadioButton radioButtonSel1;
    private JScrollPane scrollPane2;
    private JList<Representable> treeSelIn;
    private JLabel label2;
    private JRadioButton radioButton1;
    private JCheckBox checkBoxSelMultipleObjects;
    private JRadioButton radioButtonSel2;
    private JRadioButton buttonDuplicateOnPoints;
    private JRadioButton radioButtonTranslate;
    private JCheckBox checkBoxSelMultiplePoints;
    private JRadioButton buttonDuplicateOnCurve;
    private JTextField textFieldU;
    private JLabel label4;
    private JToggleButton toggleButtonTransSel;
    private JCheckBox checkBoxSelArbitraryPoints;
    private JRadioButton buttonDuplicateOnSurface;
    private JTextField textFieldU0;
    private JTextField textField0V;
    private JRadioButton radioButtonRotate;
    private JCheckBox checkBoxEndSel;
    private JRadioButton buttonExtrudeSel;
    private JLabel label5;
    private JToggleButton toggleButtonRotSel;
    private JScrollPane scrollPane3;
    private JList<Representable> treeSelOut;
    private JButton buttonClearSel;
    private JButton button1;
    private JPanel panel9;
    private JPanel panel10;
    private JPanel panel11;
    private JPanel panel12;
    private JLabel label6;
    private JComboBox<String> meshType;
    private JPanel panelMeshEdit;
    private JCheckBox checkBoxActive2;
    private JScrollPane scrollPane6;
    JList list2;
    private JScrollPane scrollPane4;
    private JList list1;
    private JRadioButton radioButton4;
    private JRadioButton radioButton5;
    private JRadioButton radioButton6;
    private JLabel label7;
    private JSpinner spinnerX;
    private JLabel label13;
    private JTextField textFieldRowI;
    private JLabel label11;
    private JSpinner spinnerU;
    private JLabel label9;
    private JSpinner spinnerY;
    private JLabel label8;
    private JTextField textFieldRowJ;
    private JLabel label12;
    private JSpinner spinnerV;
    private JLabel label10;
    private JSpinner spinnerZ;
    private JButton button2;
    private JButton button3;
    private TexturesDrawEditMapOnObjectPart texturesDrawEditMapOnObjectPart1;
    private one.empty3.apps.gui.MyObservableList myObservableListSelIn;
    private MyObservableList myObservableListSelOut;
    private BindingGroup bindingGroup;

    public void setEditor(REditor editor) {
        this.editor = editor;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals("representable")) {
            Logger.getAnonymousLogger().info("representable changed");
            RepresentableEditor[] representableEditors = {getREditor(), getUpdateView(), getPositionEditor()};
            for (RepresentableEditor representableEditor : representableEditors) {
                if (!evt.getSource().equals(representableEditor) && evt.getNewValue() instanceof Representable) {
                    representableEditor.initValues((Representable) evt.getNewValue());
                    Logger.getAnonymousLogger().info(representableEditor.getClass().getName() + ".initValue()");
                }
            }
        } else if (evt.getPropertyName().equals("renderedImageOK")) {
            if (evt.getNewValue() == null) {
            } else {
                if (evt.getNewValue().equals(-1)) {
                    try {
                        this.getUpdateView().getzRunner().setLastImage(new Image(ImageIO.read(new File("resources/img/FAILED.PNG"))));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } else if (evt.getNewValue().equals(0)) {
                    try {
                        this.getUpdateView().getzRunner().setLastImage(new Image(ImageIO.read(new File("resources/img/WAITING.PNG"))));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    public RepresentableEditor getPositionEditor() {
        return objectEditorBase1;
    }

    public boolean isTranslateR() {
        return translateR;
    }

    public boolean isRotateR() {
        return rotateR;
    }

    public one.empty3.apps.gui.MeshEditorBean getMeshEditorProps() {
        return meshEditorProps;
    }

    public void setMeshEditorProps(MeshEditorBean meshEditorProps) {
        this.meshEditorProps = meshEditorProps;
    }
}
