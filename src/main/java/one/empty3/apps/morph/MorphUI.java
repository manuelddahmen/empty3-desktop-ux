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

package one.empty3.apps.morph;

import one.empty3.apps.gui.GuiI18nSettings;
import one.empty3.library.*;
import one.empty3.library.core.nurbs.ParametricSurface;
import one.empty3.library.core.nurbs.SurfaceParametriquePolynomiale;
import one.empty3.library.core.tribase.Plan3D;
import one.empty3.libs.Image;
import org.jcodec.api.awt.AWTSequenceEncoder;
import org.jcodec.common.io.FileChannelWrapper;
import org.jcodec.common.model.Rational;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.filechooser.FileFilter;
import java.awt.*;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.jcodec.common.io.NIOUtils.writableFileChannel;

/**
 * This class represents the user interface for the Morph application.
 * It provides methods for initializing the UI components, handling user actions, and performing image morphing operations.
 */
public class MorphUI extends JFrame {
    private static final String BUNDLE_NAME = "one.empty3.apps.gui.gui";
    private final StructureMatrix<Point3D> gridUV1;
    private final StructureMatrix<Point3D> gridUV2;
    private final StructureMatrix<Point3D> grid1;
    private final StructureMatrix<Point3D> grid2;
    ImageControls imageControl1;
    ImageControls imageControl2;
    private UUID uuid;
    private boolean computing = false;
    private File currentDirectory;
    private File image1;
    private File image2;
    private BufferedImage imageRead1;
    private BufferedImage imageRead2;
    private JMenuBar menuBar1;
    private JMenu menu1;
    private JMenuItem menuItemNew;
    private JMenuItem menuItemOpen;
    private JMenuItem menuItemSave;
    private JPanel panel5;
    private JComboBox<String> comboBoxShapeType;
    private JComboBox<String> comboBoxMethod;
    private JLabel label7;
    private JTextField textFieldResX;
    private JLabel label8;
    private JTextField textFieldResY;
    private JPanel panel3;
    private JLabel labelFinalResX;
    private JTextField textFieldFinalResX;
    private JLabel labelFinalResY;
    private JTextField textFieldFinalResY;
    private JCheckBox checkBoxHd;
    private JCheckBox checkBox1;
    private JButton button4;
    private JPanel panel1;
    private JPanel panel2;
    private JPanel panelResult;
    private JLabel label1;
    private JTextField textFieldSeconds;
    private JLabel label3;
    private JTextField textFieldFps;
    private JButton button3;
    private JButton button1;
    private JButton button2;
    private JSlider slider1;
    private PanelPoint3DUVGridIJ panelPoint3DUVGridIJ1;
    private PanelPoint3DUVGridIJ panelPoint3DUVGridIJ2;
    private JPanel panel4;
    private JButton button5;
    private JButton button6;
    private JButton label4;
    private JButton label5;
    private JTextField textFieldAddCol;
    private JTextField textFieldDelCol;
    private JTextField textFieldAddRow;
    private JTextField textFieldDelRow;
    private JLabel label6;
    private ZBufferImpl zBufferComputing;
    private ITexture text1;
    private ITexture text2;
    private String vid1;
    private String vid2;
    private VideoDecoder instance1;
    private VideoDecoder instance2;
    private int finalResY;
    private int finalResX;
    private File saveFile;
    private File currentProjectDirectory;
    private int shapeType;
    private boolean renderHd;

    public MorphUI() {
        initComponents();

        JFrame.setDefaultLookAndFeelDecorated(true);
        grid2 = new StructureMatrix<Point3D>(2, Point3D.class);
        grid1 = new StructureMatrix<Point3D>(2, Point3D.class);
        gridUV2 = new StructureMatrix<Point3D>(2, Point3D.class);
        gridUV1 = new StructureMatrix<Point3D>(2, Point3D.class);
    }


    private void initGrids(StructureMatrix<Point3D> grid, StructureMatrix<Point3D> gridUV,
                           BufferedImage imageRead, JPanel panel) {
        grid.reset();
        gridUV.reset();
        int resX = panel.getSize().width;
        int resY = panel.getSize().height;

        try {
            if (imageRead != null) {
                int i1 = Integer.parseInt(textFieldResX.getText());
                int j1 = Integer.parseInt(textFieldResY.getText());
                for (int i = 0; i <= i1; i++)
                    for (int j = 0; j <= j1; j++) {
                        grid.setElem(Point3D.n(1.0 * i / i1 * resX, 1.0 * j / j1 * resY, 0d), i, j);
                        gridUV.setElem(Point3D.n(1.0 * i / i1, 1.0 * j / j1, 0d), i, j);
                    }
            }
        } catch (NumberFormatException | NullPointerException ex) {
            ex.printStackTrace();
        }
    }

    private void buttonLoadImage1(ActionEvent e) {
        JFileChooser jFileChooser = new JFileChooser();
        jFileChooser.setFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.getName().toLowerCase().endsWith(".jpg") || f.getName().toLowerCase().endsWith(".png") ||
                        f.getName().toLowerCase().endsWith(".mp4") || f.getName().toLowerCase().endsWith(".m4a")
                        || f.getName().toLowerCase().endsWith(".avi") || f.isDirectory();
            }

            @Override
            public String getDescription() {
                return "image/jpg,png";
            }
        });
        jFileChooser.addChoosableFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.getName().toLowerCase().endsWith(".jpg") || f.getName().toLowerCase().endsWith(".png") ||
                        f.getName().toLowerCase().endsWith(".mp4") || f.getName().toLowerCase().endsWith(".m4a")
                        || f.getName().toLowerCase().endsWith(".avi");
            }

            @Override
            public String getDescription() {
                return "video/mp4,m4a,avi";
            }

        });
        if (currentDirectory != null && currentDirectory.exists()) {
            jFileChooser.setCurrentDirectory(currentDirectory);
        }

        if (jFileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            chooseFile1(jFileChooser.getSelectedFile());
        }
    }


    public void chooseFile1(File selectedFile) {
        this.image1 = selectedFile;
        try {
            imageRead1 = ImageIO.read(image1);
        } catch (Exception ex) {
            vid1 = image1.getAbsolutePath();
            imageRead1 = null;
            throw new NullPointerException("Image1==null");
        }

        currentDirectory = selectedFile.getParentFile();

        initialization();

        initGrids(grid1, gridUV1, imageRead1, panel1);
        if (imageControl1 != null) {
            imageControl1.setDisplaying(false);
            imageControl1.setRunning(false);
        }
        imageControl1 = new ImageControls(this, grid1, gridUV1,
                imageRead1, panel1, text1, panelPoint3DUVGridIJ1);
        imageControl1.setMorphUI(this);
        new Thread(imageControl1).start();
    }


    private void buttonLoadImage2(ActionEvent e) {
        JFileChooser jFileChooser = new JFileChooser();
        jFileChooser.setFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.getName().toLowerCase().endsWith(".jpg") || f.getName().toLowerCase().endsWith(".png") ||
                        f.getName().toLowerCase().endsWith(".mp4") || f.getName().toLowerCase().endsWith(".m4a")
                        || f.getName().toLowerCase().endsWith(".avi") || f.isDirectory();
            }

            @Override
            public String getDescription() {
                return "image/jpg,png {- video/mp4,m4a,avi";
            }
        });
        jFileChooser.addChoosableFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.getName().toLowerCase().endsWith(".jpg") || f.getName().toLowerCase().endsWith(".png") ||
                        f.getName().toLowerCase().endsWith(".mp4") || f.getName().toLowerCase().endsWith(".m4a")
                        || f.getName().toLowerCase().endsWith(".avi");
            }

            @Override
            public String getDescription() {
                return "video/mp4,m4a,avi";
            }
        });
        if (currentDirectory != null && currentDirectory.exists()) {
            jFileChooser.setCurrentDirectory(currentDirectory);
        }

        if (jFileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            chooseFile2(jFileChooser.getSelectedFile());
        }
    }

    public void chooseFile2(File selectedFile) {
        this.image2 = selectedFile;

        try {
            imageRead2 = ImageIO.read(image2);
        } catch (Exception ex) {
            vid2 = image2.getAbsolutePath();
            imageRead2 = null;
            throw new NullPointerException("image2==null");
        }
        currentDirectory = selectedFile.getParentFile();

        initialization();
        initGrids(grid2, gridUV2, imageRead2, panel2);
        if (imageControl2 != null) {
            imageControl2.setDisplaying(false);
            imageControl2.setRunning(false);
        }
        imageControl2 = new ImageControls(this, grid2, gridUV2, imageRead2,
                panel2, text2, panelPoint3DUVGridIJ2);
        imageControl2.setMorphUI(this);
        new Thread(imageControl2).start();
    }


    private void initialization() {
        if (imageRead1 != null)
            text1 = new ImageTexture(new Image(imageRead1));
        else if (vid1 != null) {
            text1 = new TextureMov(vid1);
            instance1 = VideoDecoderFactory.createInstance(image1, (TextureMov) text1);
            instance1.start();
        } else {
            text1 = null;
            imageRead1 = null;
            vid1 = null;
        }
        if (imageRead2 != null)
            text2 = new ImageTexture(new Image(imageRead2));
        else if (vid2 != null) {
            text2 = new TextureMov(vid2);
            instance2 = VideoDecoderFactory.createInstance(image2, (TextureMov) text2);
            instance2.start();
        } else {
            text2 = null;
            imageRead2 = null;
            vid2 = null;
        }
    }

    private void buttonGo(ActionEvent e) {
        new Thread(() -> {
            if (imageRead1 != null && imageRead2 != null) {
                File avif = new File("morphing-" + UUID.randomUUID() + ".avi");
                FileChannelWrapper out = null;
                try {
                    out = writableFileChannel(avif.getAbsolutePath());
                    AWTSequenceEncoder encoder = new AWTSequenceEncoder(out, Rational.R(25, 1));

                    Logger.getAnonymousLogger().log(Level.INFO, "STARTING. File = " + avif.getAbsolutePath());
                    int frame = 0;
                    while (frame < getFps() * getSeconds()) {
                        Logger.getAnonymousLogger()
                                .log(Level.FINE, "FrameNo" + frame);
                        BufferedImage bufferedImage = computeFrame(frame);
                        encoder.encodeImage(bufferedImage);

                        frame++;
                    }
                    Logger.getAnonymousLogger().log(Level.INFO, "DONE. File = " + avif.getAbsolutePath());

                    encoder.finish();
                    out.close();

                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }).start();
    }

    private Point3D transitionPoint(Point3D p1, Point3D p2, double r) {
        return p1.plus(p2.moins(p1).mult(r));
    }

    private void panelResultMouseClicked(MouseEvent e) {
    }

    private void panelResultMouseDragged(MouseEvent e) {
    }

    private void panelResultMouseMoved(MouseEvent e) {
    }

    private void slider1StateChanged(ChangeEvent e) {
        JSlider source = (JSlider) e.getSource();
        int value = source.getValue();
        double v = 1.0 * value / (source.getMaximum() - source.getMinimum());
        new Thread() {
            public void run() {
                int attempts = 0;
                while (isComputing() && attempts < 3) {
                    try {
                        Thread.sleep(100);
                        attempts++;
                    } catch (InterruptedException ex) {
                        throw new RuntimeException(ex);
                    }
                }
                computeFrame((int) (v * getFps() * getSeconds()));
            }
        }.start();
    }


    private BufferedImage computeFrame(int frameNo) {
        while (isComputing()) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        BufferedImage image = null;
        try {
            int seconds = getSeconds();
            int fps = getFps();

            double t = 1f * frameNo / seconds / fps;

            TextureMorphing textureMorphing = null;

            if (imageRead1 != null && imageRead2 != null && grid1 != null
                    && grid2 != null && text1 != null && text2 != null) {

                Scene scene = new Scene();

                if (text1 instanceof TextureMov) {
                    new Thread(instance1).start();
                }
                if (text2 instanceof TextureMov) {
                    new Thread(instance2).start();
                }

                StructureMatrix<Point3D> copy = grid1.copy();

                if (copy != null) {
                    setComputing(true);

                    textureMorphing = new TextureMorphing(text1, text2);
                    textureMorphing.setT(t);

                    for (int x = 0; x < copy.getData2d().size(); x++)
                        for (int y = 0; y < copy.getData2d().get(x).size(); y++) {
                            copy.setElem(transitionPoint(grid1.getElem(x, y), grid2.getElem(x, y), t), x, y);
                        }

                    int resX = getFinalResX();
                    int resY = getFinalResY();

                    Representable polygons = null;
                    MixPolygons mixPolygons = null;

                    if (shapeType == 0) {
                        if (imageControl1.getPointView().getCheckBoxNoDeformation().isSelected()
                                && imageControl2.getPointView().getCheckBoxNoDeformation().isSelected()) {

                            ImageControls[] imageControls = new ImageControls[]
                                    {imageControl1, imageControl2};
                            ParametricSurface[] surfaces = new ParametricSurface[2];
                            int i = 0;
                            for (ImageControls ic : imageControls) {
                                switch (ic.getModelIndex()) {
                                    case 0:
                                        surfaces[i] = new Polygons();
                                        ((SurfaceParametriquePolynomiale) (surfaces[i]))
                                                .setCoefficients(ic.getGrid());
                                        break;
                                    case 1:
                                        surfaces[i] = new PolygonsDistinctUV();
                                        ((PolygonsDistinctUV) (surfaces[i]))
                                                .setCoefficients(ic.getGrid());
                                        ((PolygonsDistinctUV) (surfaces[i]))
                                                .setUvMap(ic.getGridUv());
                                        break;
                                    case 2:
                                    case 3:
                                        surfaces[i] = new Plan3D();
                                        ((Plan3D) surfaces[i]).getP0().setElem(Point3D.O0);
                                        ((Plan3D) surfaces[i]).getvX().setElem(Point3D.X.mult(resX));
                                        ((Plan3D) surfaces[i]).getvY().setElem(Point3D.Y.mult(resY));
                                        break;
                                }
                                i++;
                            }
                            mixPolygons = new MixPolygons(surfaces[0], surfaces[1], text1, text2);
                        } else if (imageControl1.getPointView().getCheckBoxMorphing().isSelected()
                                && imageControl2.getPointView().getCheckBoxMorphing().isSelected()
                                && !imageControl1.getPointView().getCheckBoxUv().isSelected()
                                && !imageControl1.getPointView().getCheckBoxUv().isSelected()) {
                            polygons = new Polygons();
                            ((Polygons) polygons).setCoefficients(copy);
                        } else if (imageControl1.getPointView().getCheckBoxMorphing().isSelected()
                                && imageControl2.getPointView().getCheckBoxMorphing().isSelected()
                                && imageControl1.getPointView().getCheckBoxUv().isSelected()
                                && imageControl1.getPointView().getCheckBoxUv().isSelected()) {
                            polygons = new ShapeMorph1(text1, text2, grid1, grid2);
                            ((ShapeMorph1) polygons).setT(t);
                        } else {
                            polygons = new PolygonsDistinctUV();
                            ((PolygonsDistinctUV) polygons).setUvMap(imageControl1.getGridUv());
                            ((PolygonsDistinctUV) polygons).setCoefficients(copy);
                            ((PolygonsDistinctUV) polygons).setTexture2(textureMorphing);
                        }

                        if (mixPolygons != null) {
                            mixPolygons.texture(textureMorphing);
                            mixPolygons.setTime(t);
                            scene.add(mixPolygons);
                        } else if (polygons != null) {
                            polygons.texture(textureMorphing);
                            scene.add(polygons);
                        } else {
                            Logger.getAnonymousLogger().log(Level.SEVERE, "Polygons==null && mixPolygons==null");
                        }
                    } else {
                        polygons = new ShapeMorph1(text1, text2, grid1, grid2);
                        ((ShapeMorph1) polygons).setT(t);
                    }

                    Point3D plus = Point3D.X.mult(
                            resX / 2.).plus(Point3D.Y.mult(resY / 2.));

                    Camera camera = new Camera(Point3D.Z.mult(
                            -Math.max(resX, resY)).plus(plus), plus);
                    camera.declareProperties();

                    scene.cameraActive(camera);

                    zBufferComputing = new ZBufferImpl(resX, resY);
                    zBufferComputing.scene(scene);
                    zBufferComputing.camera(camera);

                    textureMorphing.setT(t);
                    if (mixPolygons != null)
                        mixPolygons.setTime(t);
                    if (zBufferComputing != null) {
                        zBufferComputing.draw(scene);

                        image = zBufferComputing.imageInvX();

                        ImageIcon imageIcon = new ImageIcon(image);
                        JLabel jLabelResult = new JLabel(imageIcon);

                        if (panelResult.getComponents().length > 0) {
                            panelResult.remove(0);
                        }

                        panelResult.add(jLabelResult, BorderLayout.CENTER);

                        pack();

                        Logger.getLogger(this.getClass().getSimpleName())
                                .log(Level.INFO, "Image " + frameNo + "\tEvolution: " + t);
                        setComputing(false);
                    }
                }
            }
        } catch (IllegalAccessException | CopyRepresentableError | InstantiationException e) {
            setComputing(false);
            throw new RuntimeException(e);
        }

        return image;
    }

    public int getFps() {
        return Integer.parseInt(textFieldFps.getText());
    }

    public int getSeconds() {
        return Integer.parseInt(textFieldSeconds.getText());
    }

    private void buttonSave(ActionEvent e) {
        new Thread(() -> {
            try {
                FileChannelWrapper out = writableFileChannel(new File("Video--" + UUID.randomUUID()).getAbsolutePath());
                AWTSequenceEncoder encoder = new AWTSequenceEncoder(out, Rational.R(25, 1));
                for (int frame = 0; frame < getFps() * getSeconds(); frame++) {
                    Logger.getAnonymousLogger()
                            .log(Level.FINE, "FrameNo" + frame);
                    BufferedImage i = computeFrame(frame);
                    encoder.encodeImage(i);
                }
                encoder.finish();
                out.close();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }).start();
    }

    public boolean isComputing() {
        return computing;
    }

    public void setComputing(boolean computing) {
        this.computing = computing;
    }

    public int getFinalResY() {
        return Integer.parseInt(textFieldFinalResY.getText());
    }

    public void setFinalResY(int finalResY) {
        textFieldFinalResY.setText("" + finalResY);
    }

    public int getFinalResX() {
        return Integer.parseInt(textFieldFinalResX.getText());
    }

    public void setFinalResX(int finalResX) {
        textFieldFinalResX.setText("" + finalResX);
    }

    private void panel1ComponentResized(ComponentEvent e) {
        if (grid1 != null && imageRead1 != null && panel1 != null)
            initGrids(grid1, gridUV1, imageRead1, panel1);
        if (grid2 != null && imageRead2 != null && panel2 != null)
            initGrids(grid2, gridUV2, imageRead2, panel2);
    }

    private void panel2ComponentResized(ComponentEvent e) {
        if (grid1 != null && imageRead1 != null && panel1 != null)
            initGrids(grid1, gridUV1, imageRead1, panel1);
        if (grid2 != null && imageRead2 != null && panel2 != null)
            initGrids(grid2, gridUV2, imageRead2, panel2);
    }

    private void loadPoint(ActionEvent e) {
    }

    private void savePoint(ActionEvent e) {
    }

    private void method(ActionEvent e) {
        if (imageControl1 != null && imageControl2 != null)
            switch (getComboBoxMethod().getSelectedIndex()) {
                case 0:
                    imageControl1.setMorphing(true);
                    imageControl2.setMorphing(true);
                    imageControl1.setXyUv(true);
                    imageControl2.setXyUv(true);
                    break;
                case 1:
                    imageControl1.setMorphing(false);
                    imageControl2.setMorphing(false);
                    imageControl1.setXyUv(true);
                    imageControl2.setXyUv(true);
                    break;
                case 2:
                    imageControl1.setMorphing(false);
                    imageControl2.setMorphing(false);
                    imageControl1.setXyUv(false);
                    imageControl2.setXyUv(false);
                    break;
            }
    }

    public JComboBox<String> getComboBoxMethod() {
        return comboBoxMethod;
    }

    private void open(ActionEvent e) {
        JFileChooser jFileChooser = new JFileChooser(currentProjectDirectory == null ? currentDirectory : currentProjectDirectory);
        jFileChooser.setFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.getName().toLowerCase().endsWith(".morph");
            }

            @Override
            public String getDescription() {
                return "Fichiers de Morphing empty3";
            }
        });
        jFileChooser.showOpenDialog(this);
        File f = jFileChooser.getSelectedFile();

        if (f != null) {
            File finalF = f;
            new Thread(() -> {
                Logger.getAnonymousLogger().log(Level.INFO,
                        "Create new GUI with loaded model = " + finalF.getAbsolutePath());
                MorphUI morphUI = new MorphUI();
                try {
                    DataModel dataModel = new DataModel(morphUI);
                    dataModel.load(finalF);
                    pack();
                    Logger.getAnonymousLogger().log(Level.INFO,
                            "Model created");

                    currentProjectDirectory = finalF.getParentFile();
                } catch (IOException | ClassNotFoundException ex) {
                    morphUI.dispose();
                    ex.printStackTrace();
                }
                morphUI.setVisible(true);
            }).start();
        }
    }

    public void dispose() {
        super.dispose();
        if (imageControl1 != null)
            imageControl1.setDisplaying(false);
        if (imageControl2 != null)
            imageControl2.setDisplaying(false);
    }

    private void save(ActionEvent e) {
        DataModel dataModel = new DataModel(this);
        saveFile = dataModel.file;
        if (saveFile == null) {
            JFileChooser jFileChooser = new JFileChooser(currentProjectDirectory == null ? currentDirectory : currentProjectDirectory);
            jFileChooser.setFileFilter(new FileFilter() {
                @Override
                public boolean accept(File f) {
                    return f.getName().toLowerCase().endsWith(".morph");
                }

                @Override
                public String getDescription() {
                    return "Morph project file by Empty3";
                }
            });
            jFileChooser.showSaveDialog(this);

            if (jFileChooser.getSelectedFile() != null) {
                saveFile = jFileChooser.getSelectedFile();
                dataModel.setFile(saveFile);
            }
        }
        if (saveFile != null) {
            dataModel.save(saveFile);
            currentProjectDirectory = saveFile.getParentFile();
        }
    }

    private void shapeType(ActionEvent e) {
        switch (((JComboBox<?>) (e.getSource())).getSelectedIndex()) {
            case 0 -> shapeType = 0;
            case 1 -> shapeType = 1;
            default -> throw new IllegalStateException("Unexpected value: " + e.getSource());
        }
    }

    private void checkBoxDisplayGrids(ActionEvent e) {
        if (checkBox1.isSelected()) {
            imageControl1.setDisplayGrids(true);
            imageControl2.setDisplayGrids(true);
        } else {
            imageControl1.setDisplayGrids(false);
            imageControl2.setDisplayGrids(false);
        }
    }

    private void checkBoxHd(ActionEvent e) {
        this.renderHd = true;
    }

    public JMenuBar getMenuBar1() {
        return menuBar1;
    }

    public JMenu getMenu1() {
        return menu1;
    }

    public JMenuItem getMenuItemNew() {
        return menuItemNew;
    }

    public JMenuItem getMenuItemOpen() {
        return menuItemOpen;
    }

    public JMenuItem getMenuItemSave() {
        return menuItemSave;
    }

    public JPanel getPanel5() {
        return panel5;
    }

    public JComboBox<String> getComboBoxShapeType() {
        return comboBoxShapeType;
    }

    public JLabel getLabel7() {
        return label7;
    }

    public JTextField getTextFieldResX() {
        return textFieldResX;
    }

    public JLabel getLabel8() {
        return label8;
    }

    public JTextField getTextFieldResY() {
        return textFieldResY;
    }

    public JPanel getPanel3() {
        return panel3;
    }

    public JLabel getLabelFinalResX() {
        return labelFinalResX;
    }

    public JTextField getTextFieldFinalResX() {
        return textFieldFinalResX;
    }

    public JLabel getLabelFinalResY() {
        return labelFinalResY;
    }

    public JTextField getTextFieldFinalResY() {
        return textFieldFinalResY;
    }

    public JCheckBox getCheckBoxHd() {
        return checkBoxHd;
    }

    public JCheckBox getCheckBox1() {
        return checkBox1;
    }

    public JButton getButton4() {
        return button4;
    }

    public JPanel getPanel1() {
        return panel1;
    }

    public JPanel getPanel2() {
        return panel2;
    }

    public JPanel getPanelResult() {
        return panelResult;
    }

    public JLabel getLabel1() {
        return label1;
    }

    public JTextField getTextFieldSeconds() {
        return textFieldSeconds;
    }

    public JLabel getLabel3() {
        return label3;
    }

    public JTextField getTextFieldFps() {
        return textFieldFps;
    }

    public JButton getButton3() {
        return button3;
    }

    public JButton getButton1() {
        return button1;
    }

    public JButton getButton2() {
        return button2;
    }

    public JSlider getSlider1() {
        return slider1;
    }

    public PanelPoint3DUVGridIJ getPanelPoint3DUVGridIJ1() {
        return panelPoint3DUVGridIJ1;
    }

    public PanelPoint3DUVGridIJ getPanelPoint3DUVGridIJ2() {
        return panelPoint3DUVGridIJ2;
    }

    public JPanel getPanel4() {
        return panel4;
    }

    public JButton getButton5() {
        return button5;
    }

    public JButton getButton6() {
        return button6;
    }

    public JButton getLabel4() {
        return label4;
    }

    public JButton getLabel5() {
        return label5;
    }

    public JTextField getTextFieldAddCol() {
        return textFieldAddCol;
    }

    public JTextField getTextFieldDelCol() {
        return textFieldDelCol;
    }

    public JTextField getTextFieldAddRow() {
        return textFieldAddRow;
    }

    public JTextField getTextFieldDelRow() {
        return textFieldDelRow;
    }

    public JLabel getLabel6() {
        return label6;
    }

    private static GridBagConstraints gbc(int x, int y, int w, int h, double wx, double wy) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = w;
        c.gridheight = h;
        c.weightx = wx;
        c.weighty = wy;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(3, 3, 3, 3);
        return c;
    }

    private void initComponents() {
        menuBar1 = new JMenuBar();
        menu1 = new JMenu();
        menuItemNew = new JMenuItem();
        menuItemOpen = new JMenuItem();
        menuItemSave = new JMenuItem();
        panel5 = new JPanel();
        comboBoxShapeType = new JComboBox<>();
        comboBoxMethod = new JComboBox<>();
        label7 = new JLabel();
        textFieldResX = new JTextField(4);
        label8 = new JLabel();
        textFieldResY = new JTextField(4);
        panel3 = new JPanel();
        labelFinalResX = new JLabel();
        textFieldFinalResX = new JTextField(5);
        labelFinalResY = new JLabel();
        textFieldFinalResY = new JTextField(5);
        checkBoxHd = new JCheckBox();
        checkBox1 = new JCheckBox();
        button4 = new JButton();
        panel1 = new JPanel();
        panel2 = new JPanel();
        panelResult = new JPanel();
        label1 = new JLabel();
        textFieldSeconds = new JTextField(5);
        label3 = new JLabel();
        textFieldFps = new JTextField(5);
        button3 = new JButton();
        button1 = new JButton();
        button2 = new JButton();
        slider1 = new JSlider();
        panelPoint3DUVGridIJ1 = new PanelPoint3DUVGridIJ();
        panelPoint3DUVGridIJ2 = new PanelPoint3DUVGridIJ();
        panel4 = new JPanel();
        button5 = new JButton();
        button6 = new JButton();
        label4 = new JButton();
        label5 = new JButton();
        textFieldAddCol = new JTextField(4);
        textFieldDelCol = new JTextField(4);
        textFieldAddRow = new JTextField(4);
        textFieldDelRow = new JTextField(4);
        label6 = new JLabel();

        var contentPane = getContentPane();
        contentPane.setLayout(new GridBagLayout());

        menu1.add(menuItemNew);
        menuItemOpen.addActionListener(this::open);
        menu1.add(menuItemOpen);
        menuItemSave.addActionListener(this::save);
        menu1.add(menuItemSave);
        menuBar1.add(menu1);
        setJMenuBar(menuBar1);

        panel5.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 4));
        comboBoxShapeType.setModel(new DefaultComboBoxModel<>(new String[]{
                "Polygons",
                "ShapeMorph1"
        }));
        panel5.add(comboBoxShapeType);

        comboBoxMethod.setModel(new DefaultComboBoxModel<>(new String[]{
                "Morphing",
                "Tirer les points",
                "Tirer et Stitch U,V"
        }));
        comboBoxMethod.addActionListener(e -> {
            method(e);
            shapeType(e);
        });
        panel5.add(comboBoxMethod);
        panel5.add(label7);
        textFieldResX.setText("4");
        panel5.add(textFieldResX);
        panel5.add(label8);
        textFieldResY.setText("4");
        panel5.add(textFieldResY);

        panel3.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 2));
        panel3.add(labelFinalResX);
        textFieldFinalResX.setText("400");
        panel3.add(textFieldFinalResX);
        panel3.add(labelFinalResY);
        textFieldFinalResY.setText("400");
        panel3.add(textFieldFinalResY);
        checkBoxHd.addActionListener(this::checkBoxHd);
        panel3.add(checkBoxHd);

        panel5.add(panel3);
        checkBox1.addActionListener(this::checkBoxDisplayGrids);
        panel5.add(checkBox1);

        contentPane.add(panel5, gbc(0, 0, 2, 1, 1.0, 0.0));

        button4.addActionListener(this::buttonGo);
        contentPane.add(button4, gbc(2, 0, 1, 1, 0.2, 0.0));

        panel1.setMinimumSize(new Dimension(400, 400));
        panel1.setPreferredSize(new Dimension(400, 400));
        panel1.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                panel1ComponentResized(e);
            }
        });
        panel1.setLayout(new BorderLayout());
        contentPane.add(panel1, gbc(0, 1, 1, 3, 1.0, 1.0));

        panel2.setMinimumSize(new Dimension(400, 400));
        panel2.setPreferredSize(new Dimension(400, 400));
        panel2.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                panel2ComponentResized(e);
            }
        });
        panel2.setLayout(new BorderLayout());
        contentPane.add(panel2, gbc(1, 1, 1, 3, 1.0, 1.0));

        panelResult.setMinimumSize(new Dimension(400, 400));
        panelResult.setPreferredSize(new Dimension(400, 400));
        panelResult.setLayout(new BorderLayout());
        contentPane.add(panelResult, gbc(2, 1, 1, 3, 1.0, 1.0));

        contentPane.add(label1, gbc(3, 1, 1, 1, 0.0, 0.0));
        textFieldSeconds.setText("10");
        contentPane.add(textFieldSeconds, gbc(4, 1, 1, 1, 0.2, 0.0));

        contentPane.add(label3, gbc(3, 2, 1, 1, 0.0, 0.0));
        textFieldFps.setText("25");
        contentPane.add(textFieldFps, gbc(4, 2, 1, 1, 0.2, 0.0));

        button3.addActionListener(this::buttonSave);
        contentPane.add(button3, gbc(3, 3, 2, 1, 0.2, 0.0));

        button1.addActionListener(this::buttonLoadImage1);
        contentPane.add(button1, gbc(0, 4, 1, 1, 1.0, 0.0));

        button2.addActionListener(this::buttonLoadImage2);
        contentPane.add(button2, gbc(1, 4, 1, 1, 1.0, 0.0));

        slider1.addChangeListener(this::slider1StateChanged);
        contentPane.add(slider1, gbc(2, 4, 1, 1, 1.0, 0.0));

        contentPane.add(panelPoint3DUVGridIJ1, gbc(0, 5, 1, 1, 1.0, 0.0));
        contentPane.add(panelPoint3DUVGridIJ2, gbc(1, 5, 1, 1, 1.0, 0.0));

        panel4.setLayout(new GridLayout(2, 4, 4, 4));
        textFieldAddCol.setText("1");
        textFieldDelCol.setText("1");
        textFieldAddRow.setText("1");
        textFieldDelRow.setText("1");
        panel4.add(button5);
        panel4.add(button6);
        panel4.add(label4);
        panel4.add(label5);
        panel4.add(textFieldAddCol);
        panel4.add(textFieldDelCol);
        panel4.add(textFieldAddRow);
        panel4.add(textFieldDelRow);

        contentPane.add(panel4, gbc(2, 5, 1, 1, 1.0, 0.0));
        contentPane.add(label6, gbc(0, 6, 5, 1, 1.0, 0.0));

        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);
        initComponentsI18n();

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "MorphUI.this.title", "Morph UI"));
        menu1.setText(GuiI18nSettings.getString(bundle, "MorphUI.menu1.text", "File"));
        menuItemNew.setText(GuiI18nSettings.getString(bundle, "MorphUI.menuItemNew.text", "New"));
        menuItemOpen.setText(GuiI18nSettings.getString(bundle, "MorphUI.menuItemOpen.text", "Open"));
        menuItemSave.setText(GuiI18nSettings.getString(bundle, "MorphUI.menuItemSave.text", "Save"));
        label7.setText(GuiI18nSettings.getString(bundle, "MorphUI.label7.text", "Grid X"));
        label8.setText(GuiI18nSettings.getString(bundle, "MorphUI.label8.text", "Grid Y"));
        labelFinalResX.setText(GuiI18nSettings.getString(bundle, "MorphUI.labelFinalResX.text", "Final Res X"));
        labelFinalResY.setText(GuiI18nSettings.getString(bundle, "MorphUI.labelFinalResY.text", "Final Res Y"));
        checkBoxHd.setText(GuiI18nSettings.getString(bundle, "MorphUI.checkBoxHd.text", "HD"));
        checkBox1.setText(GuiI18nSettings.getString(bundle, "MorphUI.checkBox1.text", "Display grid"));
        button4.setText(GuiI18nSettings.getString(bundle, "MorphUI.button4.text", "GO"));
        label1.setText(GuiI18nSettings.getString(bundle, "MorphUI.label1.text", "Seconds"));
        label3.setText(GuiI18nSettings.getString(bundle, "MorphUI.label3.text", "FPS"));
        button3.setText(GuiI18nSettings.getString(bundle, "MorphUI.button3.text", "Save as"));
        button1.setText(GuiI18nSettings.getString(bundle, "MorphUI.button1.text", "Load 1"));
        button2.setText(GuiI18nSettings.getString(bundle, "MorphUI.button2.text", "Load 2"));
        button5.setText(GuiI18nSettings.getString(bundle, "MorphUI.button5.text", "Add col"));
        button6.setText(GuiI18nSettings.getString(bundle, "MorphUI.button6.text", "Del col"));
        label4.setText(GuiI18nSettings.getString(bundle, "MorphUI.label4.text", "Add row"));
        label5.setText(GuiI18nSettings.getString(bundle, "MorphUI.label5.text", "Del row"));
        label6.setText(GuiI18nSettings.getString(bundle, "MorphUI.label6.text", "Bottom bar"));
    }

    public ImageControls getImageControls1() {
        return imageControl1;
    }

    public ImageControls getImageControls2() {
        return imageControl2;
    }
}
