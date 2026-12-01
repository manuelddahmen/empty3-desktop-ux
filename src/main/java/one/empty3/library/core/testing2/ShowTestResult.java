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

/*
 * 2013 Manuel Dahmen
 */
package one.empty3.library.core.testing2;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import one.empty3.apps.gui.GuiI18nSettings;
import one.empty3.apps.testobject.IShowTestResult;
import one.empty3.library.ImageContainer;
import one.empty3.library.core.testing.jvm.TestObjetUx;
import one.empty3.libs.Color;
import one.empty3.libs.Image;

import one.empty3.library.core.testing.jvm.TextAreaOutputStream;
import one.empty3.library.core.testing.jvm.ViewerFrame;
import org.jcodec.api.awt.AWTSequenceEncoder;
import org.jcodec.common.io.FileChannelWrapper;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.model.Rational;

import javax.imageio.ImageIO;
import javax.swing.*;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/*__
 * @author Manuel DAHMEN
 */
public final class ShowTestResult extends JFrame implements Runnable, IShowTestResult {
    private static final String BUNDLE_NAME = "one.empty3.library.core.testing2.bundle";
    private static final long serialVersionUID = -7844993762133687210L;
    private final JTextArea jTextAreaMessage = new JTextArea("");
    private Image image = null;
    private ImageContainer biic;
    private boolean stop = false;

    private JMenuBar menuBar1;
    private JMenu menu1;
    private JMenuItem menuItem4;
    private JMenuItem menuItem1;
    private JMenuItem menuItem2;
    private JMenuItem menuItem3;
    private JSplitPane jSplitPane1;
    private JPanel jPanel1;
    private JSplitPane jSplitPane2;
    private JPanel jPanel2;
    private JCheckBox jCheckBoxOGL;
    private JCheckBox jCheckBoxModeles;
    private JCheckBox jCheckBoxFilmRec;
    private JCheckBox jCheckBoxImagesRec;
    private JTextField jTextField2;
    private JButton button3;
    private JButton jButtonDemarrerNouveauFilm;
    private JTextField jTextField1;
    private JButton button4;
    private JButton buttonShowModel;
    private JButton button2;
    private JTextField textFieldFilename;
    private JButton button1;
    private JScrollPane scrollPane1;
    private JEditorPane editorPane1;
    private TestObjetUx testRef;

    private Throwable throwable;
    private int movieNo = 1;
    private int frameNo = 1;
    private JTable jTableEquations = new JTable();
    private boolean displaying = true;
    private ViewerFrame windowGl = null;

    /*__
     * Creates new form ShowTestResult
     */
    public ShowTestResult() {
        initComponents();

        jPanel1.setSize(jPanel1.getWidth(), 300);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        PrintStream out = new PrintStream(new TextAreaOutputStream(jTextAreaMessage));

        System.setOut(out);
        System.setErr(out);

        Logger.getAnonymousLogger().log(Level.INFO, "Hello World");

    }

    public ShowTestResult(Image ri) {
        initComponents();

        image = ri;

        if (image != null) {
            setSize(new Dimension(image.getWidth(), image.getHeight()));
        }
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        addKeyListener(new KeyListener() {

            private boolean stop;

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyChar() == 'P' || e.getKeyChar() == 'p') {
                    if (testRef != null && testRef instanceof Runnable) {
                        testRef.PAUSE();
                    }
                }
                if (e.getKeyChar() == 'S' || e.getKeyChar() == 's') {
                    if (testRef != null && testRef instanceof Runnable) {
                        testRef.stop();
                        stop = true;
                        dispose();
                    }
                }

            }

            @Override
            public void keyReleased(KeyEvent e) {
            }

            @Override
            public void keyTyped(KeyEvent e) {
            }

        });

        pack();
    }


    public void dessine() {
        if (biic != null && biic.getImage() != null) {
            image = new Image(biic.getImage().getElem());
            if (image.getBi() != null) {
                if (jPanel1 != null) {
                    Graphics g = jPanel1.getGraphics();
                    if (g != null) {
                        if (isDisplaying()) {
                            jPanel1.getGraphics().drawImage(image.getBi(), 0, 0,
                                    jPanel1.getWidth(), jPanel1.getHeight(), 0, 0,
                                    image.getWidth(), image.getHeight(), null);
                        }
                        jPanel1.getGraphics().drawString(" ? Pause ? " + testRef.isPause() + " ? Pause active ? " + testRef.isPauseActive(), 50, 10);
                        jTextField1.setText("Frame n° " + (testRef.frame() + 1) + "/" + testRef.getMaxFrames());
                    }

                }
            }
        }
    }

    private void parcourir(ActionEvent e) {
        jButton1ActionPerformed(e);
    }

    private void pause(ActionEvent e) {
        jButton2ActionPerformed(e);
    }

    private void formWindowClosing1(ActionEvent e) {
        jButton3ActionPerformed(e);
    }

    private void formWindowClosing(ActionEvent e) {
        jButton3ActionPerformed(e);
    }

    public JSplitPane getJSplitPane1() {
        return this.jSplitPane1;
    }

    public JPanel getJPanel1() {
        return this.jPanel1;
    }

    public JSplitPane getJSplitPane2() {
        return this.jSplitPane2;
    }

    public JPanel getJPanel2() {
        return this.jPanel2;
    }

    public JCheckBox getJCheckBoxOGL() {
        return this.jCheckBoxOGL;
    }

    public JCheckBox getJCheckBoxModeles() {
        return this.jCheckBoxModeles;
    }

    public JCheckBox getJCheckBoxFilmRec() {
        return this.jCheckBoxFilmRec;
    }

    public JCheckBox getJCheckBoxImagesRec() {
        return this.jCheckBoxImagesRec;
    }

    public JTextField getJTextField1() {
        return this.jTextField1;
    }

    public JTextField getJTextField2() {
        return this.jTextField2;
    }

    public JButton getJButtonDemarrerNouveauFilm() {
        return this.jButtonDemarrerNouveauFilm;
    }

    public JButton getButton2() {
        return this.button2;
    }

    public JButton getButton3() {
        return this.button3;
    }

    public JButton getButton4() {
        return this.button4;
    }

    public JMenuBar getMenuBar1() {
        return this.menuBar1;
    }

    public JMenu getMenu1() {
        return this.menu1;
    }

    public JMenuItem getMenuItem1() {
        return this.menuItem1;
    }

    public JMenuItem getMenuItem2() {
        return this.menuItem2;
    }

    public JMenuItem getMenuItem3() {
        return this.menuItem3;
    }

    public JMenuItem getMenuItem4() {
        return this.menuItem4;
    }

    public JButton getButtonShowModel() {
        return this.buttonShowModel;
    }

    private void showModel(ActionEvent e) {
        File writtenFile = testRef.getWrittenFile();
        if (writtenFile != null) {
            if (!Desktop.isDesktopSupported()) {
                return;
            }

            Desktop desktop = Desktop.getDesktop();
            if (!desktop.isSupported(Desktop.Action.BROWSE)) {
                return;
            }

            try {
                desktop.browse(writtenFile.toURI());
            } catch (IOException ex) {
                ex.printStackTrace();
                return;
            }

            return;
        }
    }

    public JScrollPane getScrollPane1() {
        return this.scrollPane1;
    }

    public JEditorPane getEditorPane1() {
        return this.editorPane1;
    }

    private void jPanelPreviewImageMouseClicked(MouseEvent e) {
        dessine();
    }


    public JTextField getTextFieldFilename() {
        return this.textFieldFilename;
    }

    public JButton getButton1() {
        return this.button1;
    }

    private void buttonEncodeAll(ActionEvent e) {

        File avif = new File(testRef.getDir().getAbsolutePath() + File.separator
                + testRef.sousdossier + this.getClass().getName() + "__" + testRef.filmName + (testRef.getIdxFilm() + "_" + UUID.randomUUID()) + ".AVI");

        FileChannelWrapper out = null;
        AWTSequenceEncoder encoder = null;
        try {
            out = NIOUtils.writableFileChannel(avif.getAbsolutePath());
            encoder = new AWTSequenceEncoder(out, Rational.R(25, 1));
        } catch (IOException ioException) {
            ioException.printStackTrace();
            NIOUtils.closeQuietly(out);
        }
        boolean aviOpen = true;

        File dir = new File(testRef.getDir().getAbsoluteFile() + File.separator + testRef.sousdossier);

        try {
            File[] files = dir.listFiles();
            if (files != null && encoder != null) {
                for (File file : files) {
                    if (file.isFile() && file.exists()) {
                        try {
                            Image read = new Image(ImageIO.read(file));
                            if (read != null) {
                                assert encoder != null;
                                encoder.encodeImage(read);
                            }
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        } catch (RuntimeException ex) {
                            ex.printStackTrace();
                        }

                    }
                }
                encoder.finish();
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void editorPane1MouseClicked(MouseEvent e) {
        // TODO add your code here
    }


    public void exceptionReception(Exception t) {
        this.throwable = t;
        try {
            image = new Image(
                    ImageIO.read(
                            getClass().getResourceAsStream("one/empty3/library/core/testing2/RESULT_FAILURE.png")
                    )
            );
        } catch (IOException e) {

        }

    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        this.menuBar1 = new JMenuBar();
        this.menu1 = new JMenu();
        this.menuItem4 = new JMenuItem();
        this.menuItem1 = new JMenuItem();
        this.menuItem2 = new JMenuItem();
        this.menuItem3 = new JMenuItem();
        this.jSplitPane1 = new JSplitPane();
        this.jPanel1 = new JPanel();
        this.jSplitPane2 = new JSplitPane();
        this.jPanel2 = new JPanel();
        this.jCheckBoxOGL = new JCheckBox();
        this.jCheckBoxModeles = new JCheckBox();
        this.jCheckBoxFilmRec = new JCheckBox();
        this.jCheckBoxImagesRec = new JCheckBox();
        this.jTextField2 = new JTextField();
        this.button3 = new JButton();
        this.jButtonDemarrerNouveauFilm = new JButton();
        this.jTextField1 = new JTextField();
        this.button4 = new JButton();
        this.buttonShowModel = new JButton();
        this.button2 = new JButton();
        this.textFieldFilename = new JTextField();
        this.button1 = new JButton();
        this.scrollPane1 = new JScrollPane();
        this.editorPane1 = new JEditorPane();

        //======== this ========
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setBackground(new java.awt.Color(0xccccff));
        if (getClass().getResource("/one/empty3/library/mite.png") != null) {
            setIconImage(new ImageIcon(getClass().getResource("/one/empty3/library/mite.png")).getImage());
        }
        setUndecorated(false);
        setPreferredSize(new Dimension(640, 800));
        var contentPane = getContentPane();

        //======== menuBar1 ========
        {
            //======== menu1 ========
            {
                this.menu1.add(this.menuItem4);
                this.menu1.add(this.menuItem1);
                this.menu1.add(this.menuItem2);
                this.menu1.add(this.menuItem3);
            }
            this.menuBar1.add(this.menu1);
        }
        setJMenuBar(this.menuBar1);

        //======== jSplitPane1 ========
        {
            try {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } catch (Exception ex) {
                System.err.println("Failed to initialize LaF");
            }

            this.jSplitPane1.setOrientation(JSplitPane.VERTICAL_SPLIT);
            this.jSplitPane1.setContinuousLayout(true);
            this.jSplitPane1.setResizeWeight(0.8);

            //======== jPanel1 ========
            {
                this.jPanel1.setBackground(new Color(0xccffcc));
                this.jPanel1.setMinimumSize(new Dimension(200, 200));
                this.jPanel1.setAlignmentX(0.0F);
                this.jPanel1.setAlignmentY(0.0F);
                this.jPanel1.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        jPanelPreviewImageMouseClicked(e);
                    }
                });
            }
            this.jSplitPane1.setTopComponent(this.jPanel1);

            //======== jSplitPane2 ========
            {
                this.jSplitPane2.setMinimumSize(new Dimension(200, 200));

                //======== jPanel2 ========
                {
                    this.jPanel2.setLayout(new GridBagLayout());

                    //---- jCheckBoxOGL ----
                    if (getClass().getResource("/one/empty3/library/core/testing2/RESULT_SUCCESS.jpg") != null) {
                        this.jCheckBoxOGL.setSelectedIcon(new ImageIcon(getClass().getResource("/one/empty3/library/core/testing2/RESULT_SUCCESS.jpg")));
                        this.jCheckBoxModeles.setSelectedIcon(new ImageIcon(getClass().getResource("/one/empty3/library/core/testing2/RESULT_SUCCESS.jpg")));
                        this.jCheckBoxFilmRec.setSelectedIcon(new ImageIcon(getClass().getResource("/one/empty3/library/core/testing2/RESULT_SUCCESS.jpg")));
                        this.jCheckBoxImagesRec.setSelectedIcon(new ImageIcon(getClass().getResource("/one/empty3/library/core/testing2/RESULT_SUCCESS.jpg")));
                    }
                    this.jCheckBoxOGL.addActionListener(e -> jCheckBoxOGLActionPerformed(e));
                    this.jPanel2.add(this.jCheckBoxOGL, new GridBagConstraints(0, 0, 1, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- jCheckBoxModeles ----
                    this.jCheckBoxModeles.addActionListener(e -> jCheckBoxModelesActionPerformed(e));
                    this.jPanel2.add(this.jCheckBoxModeles, new GridBagConstraints(1, 0, 1, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- jCheckBoxFilmRec ----
                    this.jCheckBoxFilmRec.addActionListener(e -> jCheckBoxFilmRecActionPerformed(e));
                    this.jPanel2.add(this.jCheckBoxFilmRec, new GridBagConstraints(2, 0, 1, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- jCheckBoxImagesRec ----
                    this.jCheckBoxImagesRec.addActionListener(e -> jCheckBoxImagesRecActionPerformed(e));
                    this.jPanel2.add(this.jCheckBoxImagesRec, new GridBagConstraints(3, 0, 1, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- jTextField2 ----
                    this.jTextField2.setText("movie#no");
                    this.jPanel2.add(this.jTextField2, new GridBagConstraints(0, 1, 1, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- button3 ----
                    this.button3.addActionListener(e -> pause(e));
                    this.jPanel2.add(this.button3, new GridBagConstraints(0, 2, 1, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- jButtonDemarrerNouveauFilm ----
                    this.jButtonDemarrerNouveauFilm.addActionListener(e -> jButtonDemarrerNouveauFilmActionPerformed(e));
                    this.jPanel2.add(this.jButtonDemarrerNouveauFilm, new GridBagConstraints(1, 1, 1, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- jTextField1 ----
                    this.jTextField1.setText("frame#no");
                    this.jPanel2.add(this.jTextField1, new GridBagConstraints(2, 1, 2, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- button4 ----
                    this.button4.addActionListener(e -> formWindowClosing1(e));
                    this.jPanel2.add(this.button4, new GridBagConstraints(1, 2, 1, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- buttonShowModel ----
                    this.buttonShowModel.addActionListener(e -> showModel(e));
                    this.jPanel2.add(this.buttonShowModel, new GridBagConstraints(2, 2, 2, 1, 1.0, 1.0,
                            GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                    //---- button2 ----
                    this.button2.addActionListener(e -> parcourir(e));
                    this.jPanel2.add(this.button2, new GridBagConstraints(0, 3, 1, 1, 1.0, 0.0,
                            GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));
                    this.jPanel2.add(this.textFieldFilename, new GridBagConstraints(1, 3, 1, 1, 1.0, 0.0,
                            GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                    //---- button1 ----
                    this.button1.addActionListener(e -> buttonEncodeAll(e));
                    this.jPanel2.add(this.button1, new GridBagConstraints(2, 3, 2, 1, 1.0, 0.0,
                            GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));
                }
                this.jSplitPane2.setLeftComponent(this.jPanel2);

                //======== scrollPane1 ========
                {
                    //---- editorPane1 ----
                    this.editorPane1.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            editorPane1MouseClicked(e);
                        }
                    });
                    this.scrollPane1.setViewportView(this.editorPane1);
                }
                this.jSplitPane2.setRightComponent(this.scrollPane1);
            }
            this.jSplitPane1.setBottomComponent(this.jSplitPane2);
        }

        GroupLayout contentPaneLayout = new GroupLayout(contentPane);
        contentPane.setLayout(contentPaneLayout);
        contentPaneLayout.setHorizontalGroup(
                contentPaneLayout.createParallelGroup()
                        .addGroup(contentPaneLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(this.jSplitPane1)
                                .addContainerGap())
        );
        contentPaneLayout.setVerticalGroup(
                contentPaneLayout.createParallelGroup()
                        .addComponent(this.jSplitPane1, GroupLayout.Alignment.TRAILING, GroupLayout.DEFAULT_SIZE, 432, Short.MAX_VALUE)
        );

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        setSize(920, 485);
        setLocationRelativeTo(getOwner());
    }

    private void jButton1ActionPerformed(ActionEvent evt) {
        Runtime runtime = Runtime.getRuntime();
        try {
            runtime.exec("explorer \"" + testRef.getSubfolder().getAbsolutePath() + "\"");
        } catch (IOException ex) {
            Logger.getLogger(ShowTestResult.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void jButton2ActionPerformed(ActionEvent evt) {
        testRef.PAUSE();
    }

    private void jButton3ActionPerformed(ActionEvent evt) {
        testRef.stop();
        stop = true;
        dispose();
    }

    public void toggleTestOption(int GEN_OPT, boolean value) {
        testRef.setGenerate(testRef.getGenerate() | ((value ? 1 : 0) | GEN_OPT));
    }

    private void jCheckBoxOGLActionPerformed(ActionEvent evt) {
        toggleTestOption(TestObjetUx.GENERATE_OPENGL, jCheckBoxOGL.isSelected());
        if ((testRef.getGenerate() & TestObjetUx.GENERATE_OPENGL) > 0
                && windowGl == null) {
            testRef.setThreadGLafter(new Thread() {
                {
                    windowGl = new

                            ViewerFrame("TestObjetUx : " + testRef.getClass());
                    if (!windowGl.isVisible()) {
                        windowGl.setVisible(true);

                    }
                }
            });
        }
    }

    private void jCheckBoxModelesActionPerformed(ActionEvent evt) {
        toggleTestOption(TestObjetUx.GENERATE_MODEL, jCheckBoxModeles.isSelected());
    }

    private void jCheckBoxFilmRecActionPerformed(ActionEvent evt) {
        toggleTestOption(TestObjetUx.GENERATE_MOVIE, jCheckBoxFilmRec.isSelected());
    }

    private void jCheckBoxImagesRecActionPerformed(ActionEvent evt) {
        toggleTestOption(TestObjetUx.GENERATE_IMAGE, jCheckBoxImagesRec.isSelected());
    }

    private void jButtonDemarrerNouveauFilmActionPerformed(ActionEvent evt) {
        testRef.startNewMovie();
        jTextField2.setText("New movie" + ++movieNo);
    }

    private void jSliderXPropertyChange(java.beans.PropertyChangeEvent evt) {
    }

    private void jSliderYPropertyChange(java.beans.PropertyChangeEvent evt) {
    }

    private void jSliderZPropertyChange(java.beans.PropertyChangeEvent evt) {
    }

    private void jSliderXYZPropertyChange(java.beans.PropertyChangeEvent evt) {
    }

    private void jButton5ActionPerformed(ActionEvent evt) {
        String sx = "0", sy = "0", sz = "0";
        sx = (String) jTableEquations.getCellEditor(0, 1).getCellEditorValue();
        sy = (String) jTableEquations.getCellEditor(1, 1).getCellEditorValue();
        sz = (String) jTableEquations.getCellEditor(2, 1).getCellEditorValue();
    }

    private void formWindowClosing(WindowEvent evt) {
        testRef.stop();
    }

    public double valuePC(int v) {
        double vv = 2 * Math.PI / 100 * v;
        return vv;
    }

    public void loadImage(Image ri) {
        this.image = new Image(ri);
        if (image != null) {
            setSize(new Dimension(image.getWidth(), image.getHeight()));
        }
    }

    @Override
    public void run() {
        while (!stop) {
            try {
                Thread.sleep(20);
            } catch (InterruptedException ex) {
                Logger.getLogger(ShowTestResult.class.getName()).log(
                        Level.SEVERE, null, ex);
            }
        }
    }

    public void setImageContainer(one.empty3.library.ImageContainer imageContainer) {
        this.biic = imageContainer;
    }

    public void setTestObjetUx(TestObjetUx testObjet) {
        this.testRef = testObjet;

        jCheckBoxImagesRec.setSelected(
                testRef.getGenerate(TestObjetUx.GENERATE_IMAGE));
        jCheckBoxFilmRec.setSelected(
                testRef.getGenerate(TestObjetUx.GENERATE_MOVIE));
        jCheckBoxModeles.setSelected(
                testRef.getGenerate(TestObjetUx.GENERATE_MODEL));
        setTitle(testObjet.getClass().getCanonicalName());

    }

    public void stopThreads() {
        stop = true;
    }

    public void setMessage(String message) {
        //jTextAreaMessage.setText(jTextAreaMessage.getText() + "\n" + message);
    }


    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        this.menu1.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.menu1.text", "File"));
        this.menuItem4.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.menuItem4.text", "Open"));
        this.menuItem1.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.menuItem1.text", "Save"));
        this.menuItem2.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.menuItem2.text", "Export"));
        this.menuItem3.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.menuItem3.text", "Quit"));
        this.jCheckBoxOGL.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.jCheckBoxOGL.text", "Open GL"));
        this.jCheckBoxModeles.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.jCheckBoxModeles.text", "Models"));
        this.jCheckBoxFilmRec.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.jCheckBoxFilmRec.text", "Record movie"));
        this.jCheckBoxImagesRec.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.jCheckBoxImagesRec.text", "Record images"));
        this.button3.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.button3.text", "Pause"));
        this.jButtonDemarrerNouveauFilm.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.jButtonDemarrerNouveauFilm.text", "(Close and) create new"));
        this.button4.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.button4.text", "Quit"));
        this.buttonShowModel.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.buttonShowModel.text", "Show model"));
        this.button2.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.button2.text", "Browse"));
        this.button1.setText(GuiI18nSettings.getString(bundle, "ShowTestResult.button1.text", "Encode all"));
    }


    private boolean isDisplaying() {
        return displaying;
    }

    public void setDisplaying(boolean b) {
        this.displaying = b;
    }

    public ViewerFrame getWindowGl() {
        return windowGl;
    }

    public void setWindowGl(ViewerFrame windowGl) {
        this.windowGl = windowGl;
    }

    public void setTestObjet(TestObjetUx testObjetUx) {
    }
}
