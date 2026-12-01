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

package one.empty3.apps.facedetect.vecmesh;

import one.empty3.apps.facedetect.JFrameEditPolygonsMappings;
import one.empty3.apps.feature.app.replace.javax.imageio.ImageIO;
import one.empty3.apps.gui.GuiI18nSettings;
import one.empty3.library.*;
import one.empty3.library.ZBufferImpl;
import one.empty3.library.core.export.ObjExport;
import one.empty3.library.core.export.STLExport;
import one.empty3.library.core.tribase.Plan3D;
import one.empty3.library.core.tribase.Tubulaire3;
import one.empty3.library.objloader.E3Model;

import javax.swing.*;
import javax.swing.filechooser.FileFilter;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.Collection;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author Manuel Dahmen
 * 18-12-2023
 */
public class VecMeshEditorGui extends JFrame {
    private static final String BUNDLE_NAME = "one.empty3.apps.facedetect.Bundle";
    private static final int TYPE_CONTAINER_CLASS_VEC_HEIGHT_MAP = 0;
    private static final int TYPE_CONTAINER_CLASS_VORONOI_HEIGHTS = 1;
    private static int instanceCount = 0;
    private JFrameEditPolygonsMappings parent2;
    private BufferedImage texture;
    private File currentFile;
    private Class<? extends Representable> defaultClassRepresentable = Tubulaire3.class;
    private Class<? extends Representable> representableClass = defaultClassRepresentable;
    private ZBufferImpl zBuffer;
    private VecMeshEditor model;
    private int resX;
    private int resY;
    private Config config;
    private Collection<File> imagesTextures = new HashSet<>();
    private File fileTexture = null;
    private int containerClassType = 0;
    private File calcvecFile;


    public VecMeshEditorGui(E3Model model, JFrameEditPolygonsMappings parent2) {
        initComponents();

        this.parent2 = parent2;
        config = new Config();

        currentFile = new File(config.getDefaultCodeVecMesh());

        setDefaultFile();

        Output.setGetText(buttonOutput);

        instanceCount++;
        Logger.getAnonymousLogger().log(Level.INFO, "Instance==1 : " + (instanceCount == 1));

        setVisible(true);
    }

    private void menuItemSave(ActionEvent e) {
        String text = getTextAreaCode().getText();
        int columns = getTextFieldRows();
        if (currentFile != null && currentFile.exists()) {
            try {
                PrintWriter fileOutputStream = new PrintWriter(calcvecFile);
                fileOutputStream.println(columns);
                fileOutputStream.println(text);
            } catch (FileNotFoundException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    public void setDefaultFile() {
        getDefaultOrNewFileTextCode();
    }

    private void getDefaultOrNewFileTextCode() {
        if (!currentFile.exists()) {
            try {
                calcvecFile = new File(currentFile.getAbsolutePath() + File.separator + "FaceDetect.calcmathvec");
                PrintWriter printWriter = new PrintWriter(currentFile);
                printWriter.println("2");
                printWriter.println(representableClass.getCanonicalName());
                printWriter.println("heights = ((1,1),(1,1))\n" +
                        "heights.cols = 2");
                printWriter.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        try {
            try (BufferedReader reader = Files.newBufferedReader(currentFile.toPath(), Charset.defaultCharset())) {
                String line = null;
                String columnsString = reader.readLine();
                if (columnsString != null)
                    textAreaColumsCount.setText(String.valueOf(Double.parseDouble(columnsString)));
                String classNameReader = reader.readLine();
                try {
                    Class<?> aClass = getClass().getClassLoader().loadClass(classNameReader);
                    representableClass = (Class<? extends Representable>) aClass;
                } catch (ClassNotFoundException | NullPointerException e) {
                    representableClass = defaultClassRepresentable;
                }
                StringBuffer sb = new StringBuffer();
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                getTextAreaCode().setText(sb.toString());
            }
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }

    public String getDefaultCode() {
        return getTextAreaCode().getText();
    }

    private void menuItemSaveAs(ActionEvent e) {
        JFileChooser ui = new JFileChooser();
        ui.setDialogType(JFileChooser.SAVE_DIALOG);
        ui.setDialogTitle("Save as text");
        if (ui.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = ui.getSelectedFile();
            String text = getTextAreaCode().getText();

            int columns = getTextFieldRows();

            try {
                PrintWriter fileOutputStream = new PrintWriter(selectedFile);
                fileOutputStream.println(columns);
                fileOutputStream.println(representableClass.getCanonicalName());
                fileOutputStream.println(text);

                fileOutputStream.close();

                currentFile = selectedFile;

            } catch (FileNotFoundException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    private void menuItemOpen(ActionEvent e) {
        JFileChooser ui = new JFileChooser();
        ui.setDialogType(JFileChooser.OPEN_DIALOG);
        ui.setDialogTitle("Load text");
        if (ui.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = ui.getSelectedFile();

            try (BufferedReader reader = Files.newBufferedReader(currentFile.toPath(), Charset.defaultCharset())) {
                String line = "";
                String columnsString = reader.readLine();
                if (columnsString != null)
                    textAreaColumsCount.setText(String.valueOf(Double.parseDouble(columnsString)));
                String classNameReader = reader.readLine();
                try {
                    Class<?> aClass = getClass().getClassLoader().loadClass(classNameReader);
                    Object o = aClass.getConstructor().newInstance();
                    if (o instanceof Representable r) {
                        representableClass = r.getClass();
                    }
                } catch (ClassNotFoundException | InvocationTargetException | InstantiationException |
                         IllegalAccessException | NoSuchMethodException | NullPointerException ex1) {
                    representableClass = defaultClassRepresentable;
                }
                if (representableClass == null && defaultClassRepresentable != null)
                    representableClass = defaultClassRepresentable;
                else if (representableClass == null) {
                    defaultClassRepresentable = Tubulaire3.class;
                    representableClass = defaultClassRepresentable;
                }

                StringBuffer sb = new StringBuffer();
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                getTextAreaCode().setText(sb.toString());
            } catch (RuntimeException | IOException ex) {
                ex.printStackTrace();
            }

            currentFile = selectedFile;
        }
    }

    private void menuItemSphere(ActionEvent e) {
        this.representableClass = Sphere.class;
    }

    private void menuItemTube(ActionEvent e) {
        this.representableClass = Tubulaire3.class;
    }

    private void menuItemRectangle(ActionEvent e) {
        this.representableClass = Plan3D.class;
    }

    private void menuItemCube(ActionEvent e) {
        this.representableClass = Cube.class;
    }

    private void renderPoints(ActionEvent e) {
        getZBuffer().setDisplayType(ZBufferImpl.SURFACE_DISPLAY_POINTS);
    }

    private void renderLines(ActionEvent e) {
        getZBuffer().setDisplayType(ZBufferImpl.SURFACE_DISPLAY_LINES);
    }

    private void renderQuadsCol(ActionEvent e) {
        getZBuffer().setDisplayType(ZBufferImpl.SURFACE_DISPLAY_COL_QUADS);
    }

    private void renderQuadsTextured(ActionEvent e) {
        getZBuffer().setDisplayType(ZBufferImpl.SURFACE_DISPLAY_TEXT_QUADS);
    }

    private void renderAll(ActionEvent e) {
        getZBuffer().setDisplayType(ZBufferImpl.DISPLAY_ALL);
    }

    private void menuItemExportAs(ActionEvent e) {
        JFileChooser jFileChooser = new JFileChooser(currentFile.getParentFile());
        jFileChooser.setDialogType(JFileChooser.SAVE_DIALOG);
        jFileChooser.setDialogTitle("Choisir où exporter les fichiers");
        if (jFileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFile = jFileChooser.getSelectedFile();
            File currentFile1 = currentFile;
            File dir = currentFile1;
            try {
                if (!currentFile1.isDirectory() && currentFile1.exists()) {
                    return;
                }
                if (!currentFile1.isDirectory()) {
                    currentFile1.mkdir();
                }
                if (currentFile1.exists() && !currentFile1.isDirectory()) {
                    dir = new File(currentFile1.getParentFile().getAbsolutePath());
                }
                File xml = new File(dir.getAbsolutePath() + File.separator + "scene.xml");
                File moo = new File(dir.getAbsolutePath() + File.separator + "scene.moo");
                File stl = new File(dir.getAbsolutePath() + File.separator + "scene.stl");
                File obj = new File(dir.getAbsolutePath() + File.separator + "scene.obj");
                STLExport.save(stl, model.getScene(), false);
                ObjExport.save(obj, model.getScene(), false);
                PrintWriter printWriter = new PrintWriter(moo);
                printWriter.println(model.getScene().toString());
                printWriter.close();
                printWriter = new PrintWriter(xml);
                StringBuilder stringBuilder = new StringBuilder();
                model.getScene().getObjets().getElem(0).xmlRepresentation(dir.getAbsolutePath(),
                        stringBuilder, model.getScene());
                printWriter.println(stringBuilder.toString());
                printWriter.close();
            } catch (IOException ex) {
                System.err.println(ex);
            }
        }
    }

    private void resolution(ActionEvent e) {
        DimensionZBuffer dimension = new DimensionZBuffer(this);
        dimension.setVisible(true);
    }

    private void menuItemSettings(ActionEvent e) {
        config = new Config();
    }

    private void menuAddImages(ActionEvent e) {
        File direFile = currentFile == null ? new Config().getDefaultFileOutput() : currentFile;
        JFileChooser jFileChooser = new JFileChooser(direFile);
        jFileChooser.setDialogType(JFileChooser.OPEN_DIALOG);
        jFileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        jFileChooser.setFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return (f.getName().toLowerCase().endsWith(".jpg") || f.getName().toLowerCase().endsWith(".png")
                        || f.getName().toLowerCase().endsWith(".jpeg") || f.getName().toLowerCase().endsWith(".bmp"));
            }

            @Override
            public String getDescription() {
                return null;
            }
        });
        if (jFileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f1 = jFileChooser.getSelectedFile();
            File[] selectedFiles = f1 != null ? new File[]{f1} : jFileChooser.getSelectedFiles();
            for (File f : selectedFiles) {
                if (!getImages().contains(f) && f != null) {
                    if (getImages().add(f)) {
                        JMenuItem jMenuItem = new JMenuItem(f.getAbsolutePath());
                        jMenuItem.addActionListener(new AbstractAction() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                File file = new File(((JMenuItem) e.getSource()).getText());
                                if (file.exists() && file.isFile()) {
                                    texture = ImageIO.read(file);
                                    fileTexture = file;
                                    Logger.getAnonymousLogger().log(Level.INFO, "texture: " + file.getAbsolutePath());
                                } else
                                    System.err.println("File" + file + " doesn't exist");
                            }
                        });
                        menuImages.add(jMenuItem);
                    }
                }
            }
        }
    }

    private Collection<File> getImages() {
        return imagesTextures;
    }

    private void menuAddImage(ActionEvent e) {
    }

    private void menuItemHeightMap(ActionEvent e) {
        this.containerClassType = TYPE_CONTAINER_CLASS_VEC_HEIGHT_MAP;
    }

    private void menuItemVoronoi(ActionEvent e) {
        this.containerClassType = TYPE_CONTAINER_CLASS_VORONOI_HEIGHTS;
    }

    private void menuItemEditMeshHeightsForm(ActionEvent e) {
    }

    private void ok(ActionEvent e) {
        if (model != null) {
            parent2.validateCameraPosition(model);
            model.setRunningDisplay(false);
            this.setVisible(false);
            this.dispose();
        }
    }

    private void cancel(ActionEvent e) {
        if (model != null) {
            model.setRunningDisplay(false);
            this.setVisible(false);
            this.dispose();
        }
    }

    private void initComponents() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        menuBar1 = new JMenuBar();
        menu1 = new JMenu();
        menuItem12 = new JMenuItem();
        menuItem1 = new JMenuItem();
        menuItem2 = new JMenuItem();
        menuItem3 = new JMenuItem();
        menuItem11 = new JMenuItem();
        menuItem5 = new JMenuItem();
        menuItem6 = new JMenuItem();
        menu3 = new JMenu();
        menuItem4 = new JMenuItem();
        menuItem7 = new JMenuItem();
        menuItem8 = new JMenuItem();
        menuItem9 = new JMenuItem();
        menuItem10 = new JMenuItem();
        menu5 = new JMenu();
        menuItem13 = new JMenuItem();
        menuItem14 = new JMenuItem();
        menu2 = new JMenu();
        menuItemRender = new JMenuItem();
        menuItemResolution = new JMenuItem();
        menuItemRenderPoints = new JMenuItem();
        menuItemRenderLines = new JMenuItem();
        menuItemRenderQuadsCol = new JMenuItem();
        menuItemRenderQuadsTextured = new JMenuItem();
        menuItemRenderAll = new JMenuItem();
        menu4 = new JMenu();
        menuImages = new JMenu();
        menu7 = new JMenuItem();
        menu6 = new JMenu();
        menuItem15 = new JMenuItem();
        dialogPane = new JPanel();
        contentPanel = new JPanel();
        splitPane1 = new JSplitPane();
        scrollPane1 = new JScrollPane();
        textAreaCode = new JTextArea();
        panelGraphics = new JPanel();
        buttonBar = new JPanel();
        scrollPane2 = new JScrollPane();
        textAreaColumsCount = new JTextArea();
        comboBox1 = new JComboBox();
        okButton = new JButton();
        cancelButton = new JButton();
        buttonOutput = new JLabel();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        var contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        menu1.add(menuItem12);
        menuItem1.addActionListener(this::menuItemOpen);
        menu1.add(menuItem1);
        menuItem2.addActionListener(this::menuItemSave);
        menu1.add(menuItem2);
        menuItem3.addActionListener(this::menuItemSaveAs);
        menu1.add(menuItem3);
        menuItem11.addActionListener(this::menuItemExportAs);
        menu1.add(menuItem11);
        menuItem5.addActionListener(this::menuItemSettings);
        menu1.add(menuItem5);
        menu1.add(menuItem6);
        menuBar1.add(menu1);

        menuItem4.addActionListener(this::menuItemSphere);
        menu3.add(menuItem4);
        menuItem7.addActionListener(this::menuItemTube);
        menu3.add(menuItem7);
        menuItem8.addActionListener(this::menuItemRectangle);
        menu3.add(menuItem8);
        menuItem9.addActionListener(this::menuItemCube);
        menu3.add(menuItem9);
        menuItem10.addActionListener(this::menuItemEditMeshHeightsForm);
        menu3.add(menuItem10);
        menuBar1.add(menu3);

        menuItem13.addActionListener(this::menuItemHeightMap);
        menu5.add(menuItem13);
        menu5.add(menuItem14);
        menuBar1.add(menu5);

        menu2.add(menuItemRender);
        menuItemResolution.addActionListener(this::resolution);
        menu2.add(menuItemResolution);
        menuItemRenderPoints.addActionListener(this::renderPoints);
        menu2.add(menuItemRenderPoints);
        menuItemRenderLines.addActionListener(this::renderLines);
        menu2.add(menuItemRenderLines);
        menuItemRenderQuadsCol.addActionListener(this::renderQuadsCol);
        menu2.add(menuItemRenderQuadsCol);
        menuItemRenderQuadsTextured.addActionListener(this::renderQuadsTextured);
        menu2.add(menuItemRenderQuadsTextured);
        menuItemRenderAll.addActionListener(this::renderAll);
        menu2.add(menuItemRenderAll);
        menuBar1.add(menu2);

        menu7.addActionListener(e -> {
            menuAddImage(e);
            menuAddImages(e);
        });
        menuImages.add(menu7);
        menu4.add(menuImages);
        menu6.add(menuItem15);
        menu4.add(menu6);
        menuBar1.add(menu4);

        setJMenuBar(menuBar1);

        dialogPane.setLayout(new BorderLayout());
        contentPanel.setLayout(new BorderLayout());

        splitPane1.setMinimumSize(new Dimension(640, 480));
        splitPane1.setPreferredSize(new Dimension(800, 600));
        splitPane1.setResizeWeight(0.5);

        textAreaCode.setMinimumSize(new Dimension(320, 480));
        textAreaCode.setRows(20);
        textAreaCode.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.textAreaCode.text", "heights = ((1,1),(1,1))\nheights.cols = 2"));
        scrollPane1.setViewportView(textAreaCode);
        splitPane1.setLeftComponent(scrollPane1);

        panelGraphics.setMinimumSize(new Dimension(640, 480));
        panelGraphics.setLayout(new BorderLayout());
        splitPane1.setRightComponent(panelGraphics);

        contentPanel.add(splitPane1, BorderLayout.CENTER);
        dialogPane.add(contentPanel, BorderLayout.CENTER);

        buttonBar.setLayout(new BorderLayout(6, 4));
        buttonBar.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JPanel topButtonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        textAreaColumsCount.setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        textAreaColumsCount.setColumns(8);
        textAreaColumsCount.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.textAreaColumsCount.text", "2"));
        scrollPane2.setViewportView(textAreaColumsCount);
        topButtonRow.add(scrollPane2);
        topButtonRow.add(comboBox1);
        okButton.addActionListener(this::ok);
        topButtonRow.add(okButton);
        cancelButton.addActionListener(this::cancel);
        topButtonRow.add(cancelButton);

        buttonBar.add(topButtonRow, BorderLayout.NORTH);
        buttonBar.add(buttonOutput, BorderLayout.SOUTH);
        dialogPane.add(buttonBar, BorderLayout.PAGE_END);

        contentPane.add(dialogPane, BorderLayout.CENTER);

        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);
        initComponentsI18n();

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        menu1.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menu1.text", "File"));
        menuItem12.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem12.text", "Save project"));
        menuItem1.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem1.text", "Open"));
        menuItem2.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem2.text", "Save"));
        menuItem3.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem3.text", "Save as..."));
        menuItem11.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem11.text", "Export as ..."));
        menuItem5.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem5.text", "Settings"));
        menuItem6.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem6.text", "Exit"));

        menu3.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menu3.text", "Edit"));
        menuItem4.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem4.text", "Shape sphere"));
        menuItem7.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem7.text", "Shape tube"));
        menuItem8.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem8.text", "Shape rectangle"));
        menuItem9.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem9.text", "Shape cube"));
        menuItem10.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem10.text", "Edit mesh heights"));

        menu5.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menu5.text", "Height type"));
        menuItem13.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem13.text", "Height map"));
        menuItem14.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem14.text", "Voronoï points"));

        menu2.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menu2.text", "Render"));
        menuItemRender.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItemRender.text", "Render"));
        menuItemResolution.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItemResolution.text", "Render resolution"));
        menuItemRenderPoints.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItemRenderPoints.text", "Points"));
        menuItemRenderLines.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItemRenderLines.text", "Lines"));
        menuItemRenderQuadsCol.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItemRenderQuadsCol.text", "Quads col"));
        menuItemRenderQuadsTextured.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItemRenderQuadsTextured.text", "Quad textured"));
        menuItemRenderAll.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItemRenderAll.text", "Display all"));

        menu4.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menu4.text", "Resources"));
        menuImages.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuImages.text", "Textures images"));
        menu7.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menu7.text", "Add image"));
        menu6.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menu6.text", "Textures vidéos"));
        menuItem15.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.menuItem15.text", "Add vidéo"));

        okButton.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.okButton.text", "OK"));
        cancelButton.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.cancelButton.text", "Cancel"));
        buttonOutput.setText(GuiI18nSettings.getString(bundle, "VecMeshEditorGui.buttonOutput.text", "Output"));
    }

    private JMenuBar menuBar1;
    private JMenu menu1;
    private JMenuItem menuItem12;
    private JMenuItem menuItem1;
    private JMenuItem menuItem2;
    private JMenuItem menuItem3;
    private JMenuItem menuItem11;
    private JMenuItem menuItem5;
    private JMenuItem menuItem6;
    private JMenu menu3;
    private JMenuItem menuItem4;
    private JMenuItem menuItem7;
    private JMenuItem menuItem8;
    private JMenuItem menuItem9;
    private JMenuItem menuItem10;
    private JMenu menu5;
    private JMenuItem menuItem13;
    private JMenuItem menuItem14;
    private JMenu menu2;
    private JMenuItem menuItemRender;
    private JMenuItem menuItemResolution;
    private JMenuItem menuItemRenderPoints;
    private JMenuItem menuItemRenderLines;
    private JMenuItem menuItemRenderQuadsCol;
    private JMenuItem menuItemRenderQuadsTextured;
    private JMenuItem menuItemRenderAll;
    private JMenu menu4;
    private JMenu menuImages;
    private JMenuItem menu7;
    private JMenu menu6;
    private JMenuItem menuItem15;
    private JPanel dialogPane;
    private JPanel contentPanel;
    private JSplitPane splitPane1;
    private JScrollPane scrollPane1;
    private JTextArea textAreaCode;
    private JPanel panelGraphics;
    private JPanel buttonBar;
    private JScrollPane scrollPane2;
    private JTextArea textAreaColumsCount;
    private JComboBox comboBox1;
    private JButton okButton;
    private JButton cancelButton;
    private JLabel buttonOutput;

    public JTextArea getTextAreaCode() {
        return textAreaCode;
    }

    public int getTextFieldRows() {
        return (int) (Double.parseDouble(textAreaColumsCount.getText()));
    }

    public JPanel getPanelGraphics() {
        return panelGraphics;
    }

    public Class<? extends Representable> getRepresentableClass() {
        return representableClass;
    }

    public void setRepresentableClass(Class<? extends Representable> representableClass) {
        this.representableClass = representableClass;
    }

    public ZBufferImpl getZBuffer() {
        if (zBuffer == null || zBuffer.la() != getPanelGraphics().getWidth() ||
                zBuffer.ha() != getPanelGraphics().getHeight()) {
            zBuffer = new ZBufferImpl(getPanelGraphics().getWidth(),
                    getPanelGraphics().getHeight());
            zBuffer.setDisplayType(ZBufferImpl.SURFACE_DISPLAY_POINTS);
            zBuffer.setIncrementOptimizer(new ZBufferImpl.IncrementOptimizer(ZBufferImpl.IncrementOptimizer.Strategy.ENSURE_MINIMUM_DETAIL, 0.01));
            if (zBuffer != null) {
                zBuffer.setDisplayType(zBuffer.getDisplayType());
            } else {
                zBuffer.setDisplayType(ZBufferImpl.SURFACE_DISPLAY_COL_QUADS);
            }
        }
        return zBuffer;
    }

    public void setModel(VecMeshEditor vecMeshEditor) {
        this.model = vecMeshEditor;
    }

    public void setResY(int i) {
        this.resY = i;
    }

    public void setResX(int j) {
        this.resX = j;
    }

    public int getResX() {
        return resX;
    }

    public int getResY() {
        return resY;
    }

    public BufferedImage getTexture() {
        return texture;
    }

    public void setTexture(BufferedImage texture) {
        this.texture = texture;
    }

    public File getFileTexture() {
        return fileTexture;
    }
}
