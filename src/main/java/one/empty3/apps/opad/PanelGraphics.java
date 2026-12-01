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

package one.empty3.apps.opad;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import one.empty3.apps.gui.GuiI18nSettings;
import one.empty3.apps.opad.menu.LevelMenu;
import one.empty3.apps.opad.server.GameClient;
import one.empty3.library.Point3D;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/*__
 *
 * Meta Description missing
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class PanelGraphics extends JDialog {
    private static final String BUNDLE_NAME = "one.empty3.apps.opad.Bundle";
    private final PanelGraphics panelGraphics;
    LevelMenu levelMenu = new LevelMenu();
    private int renderer = 0;


    /*__
     * Creates new form PanelGraphics
     */
    public PanelGraphics(Frame parent, boolean modal) {
        super(parent, modal);
        Point3D.useTreuVectorialProduct = true;
        initComponents();
        initPlayersList();
        FlatLaf.updateUI();
        panelGraphics = this;
    }

    private void jRadioButtonECGraphActionPerformed(ActionEvent e) {
        this.renderer = 0;
    }

    private void jRadioButtonOGLGraphActionPerformed(ActionEvent e) {
        this.renderer = 1;
    }

    private void initPlayersList() {
        ArrayList<Player> localPlayers = new ArrayList();
        try {
            localPlayers = Game.getLocalPlayers();

            ArrayList<String> playersNames = new ArrayList<String>();
            for (Player localPlayer : localPlayers) {
                playersNames.add(localPlayer.getName());
            }
            String[] playersnamesArray = new String[playersNames.size() + 1];
            int i = 0;
            for (String s : playersNames) {
                playersnamesArray[i] = s;
                i++;
            }
            playersnamesArray[i] = "New player";

            jComboBoxNom = new JComboBox<>();
            jComboBoxNom.setModel(new DefaultComboBoxModel<>(
                    playersnamesArray
            ));
            jComboBoxNom.setAction(new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (((String) jComboBoxNom.getSelectedItem()).equals("New player")) {
                        NewPlayerDialog newPlayerDialog = new NewPlayerDialog((Frame) getParent(), true);
                        newPlayerDialog.setVisible(true);
                        newPlayerDialog.dispose();

                        initPlayersList();
                    }
                }
            });
        } catch (Exception ex) {
        }

    }

    private void initComponents() {
        jLabel1 = new JLabel();
        jLabel2 = new JLabel();
        jTextFieldNom = new JTextField();
        jLabel3 = new JLabel();
        jRadioButtonECGraph = new JRadioButton();
        jRadioButtonOGLGraph = new JRadioButton();
        jLabel4 = new JLabel();
        jComboBoxTerrain = new JComboBox<>();
        jButtonStart = new JButton();
        jButtonMulti = new JButton();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new Color(51, 0, 255));
        setName("Form");
        setResizable(false);
        setAutoRequestFocus(false);
        setForeground(Color.lightGray);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                formWindowClosed(e);
            }
        });
        Container contentPane = getContentPane();

        jLabel1.setFont(new Font("Parchment", Font.PLAIN, 48));
        jLabel1.setForeground(new java.awt.Color(51, 0, 255));
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setName("jLabel1");
        jLabel1.setBackground(Color.white);

        jLabel2.setForeground(new Color(51, 0, 255));
        jLabel2.setLabelFor(jTextFieldNom);
        jLabel2.setName("jLabel2");

        jTextFieldNom.setForeground(new Color(51, 0, 255));
        jTextFieldNom.setName("jTextFieldNom");

        jLabel3.setForeground(new Color(51, 0, 255));
        jLabel3.setLabelFor(jRadioButtonECGraph);
        jLabel3.setName("jLabel3");

        jRadioButtonECGraph.setForeground(new Color(51, 0, 255));
        jRadioButtonECGraph.setName("jRadioButtonECGraph");
        jRadioButtonECGraph.addActionListener(e -> jRadioButtonECGraphActionPerformed(e));

        jRadioButtonOGLGraph.setForeground(new Color(51, 0, 255));
        jRadioButtonOGLGraph.setSelected(true);
        jRadioButtonOGLGraph.setName("jRadioButtonOGLGraph");
        jRadioButtonOGLGraph.addActionListener(e -> jRadioButtonOGLGraphActionPerformed(e));

        jLabel4.setForeground(new Color(51, 0, 255));
        jLabel4.setLabelFor(jComboBoxTerrain);
        jLabel4.setName("jLabel4");

        jComboBoxTerrain.setForeground(new Color(51, 0, 255));
        jComboBoxTerrain.setModel(new DefaultComboBoxModel<>(new String[]{
                "Plan",
                "Sinusoide",
                "Sinusoide Mouvante",
                "Sphere",
                "Tube"
        }));
        jComboBoxTerrain.setName("jComboBoxTerrain");

        jButtonStart.setFont(new Font("Tahoma", Font.PLAIN, 48));
        jButtonStart.setForeground(new Color(51, 0, 255));
        jButtonStart.setName("jButton1");
        jButtonStart.addActionListener(this::jButton1ActionPerformed);

        jButtonMulti.setFont(new Font("Tahoma", Font.PLAIN, 48));
        jButtonMulti.setForeground(new Color(51, 0, 255));
        jButtonMulti.addActionListener(this::jButtonMultiActionPerformed);

        GroupLayout contentPaneLayout = new GroupLayout(contentPane);
        contentPane.setLayout(contentPaneLayout);
        contentPaneLayout.setHorizontalGroup(
                contentPaneLayout.createParallelGroup()
                        .addComponent(jLabel1, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(contentPaneLayout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(contentPaneLayout.createParallelGroup()
                                        .addGroup(contentPaneLayout.createParallelGroup(GroupLayout.Alignment.TRAILING, false)
                                                .addComponent(jLabel3, GroupLayout.DEFAULT_SIZE, 197, Short.MAX_VALUE)
                                                .addComponent(jLabel2, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addComponent(jLabel4, GroupLayout.PREFERRED_SIZE, 197, GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(contentPaneLayout.createParallelGroup()
                                        .addComponent(jTextFieldNom)
                                        .addGroup(GroupLayout.Alignment.TRAILING, contentPaneLayout.createSequentialGroup()
                                                .addGroup(contentPaneLayout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                                                        .addGroup(contentPaneLayout.createSequentialGroup()
                                                                .addComponent(jRadioButtonECGraph, GroupLayout.DEFAULT_SIZE, 275, Short.MAX_VALUE)
                                                                .addGap(18, 18, 18)
                                                                .addComponent(jRadioButtonOGLGraph, GroupLayout.PREFERRED_SIZE, 154, GroupLayout.PREFERRED_SIZE))
                                                        .addComponent(jComboBoxTerrain))
                                                .addContainerGap())))
                        .addGroup(contentPaneLayout.createSequentialGroup()
                                .addGap(47, 47, 47)
                                .addGroup(contentPaneLayout.createParallelGroup()
                                        .addComponent(jButtonStart, GroupLayout.PREFERRED_SIZE, 600, GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jButtonMulti, GroupLayout.PREFERRED_SIZE, 600, GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 21, Short.MAX_VALUE))
        );
        contentPaneLayout.setVerticalGroup(
                contentPaneLayout.createParallelGroup()
                        .addGroup(contentPaneLayout.createSequentialGroup()
                                .addComponent(jLabel1, GroupLayout.PREFERRED_SIZE, 76, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(contentPaneLayout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jLabel2, GroupLayout.DEFAULT_SIZE, 51, Short.MAX_VALUE)
                                        .addComponent(jTextFieldNom))
                                .addGap(18, 18, 18)
                                .addGroup(contentPaneLayout.createParallelGroup()
                                        .addGroup(contentPaneLayout.createSequentialGroup()
                                                .addComponent(jLabel3, GroupLayout.PREFERRED_SIZE, 33, GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, 25, Short.MAX_VALUE))
                                        .addGroup(contentPaneLayout.createSequentialGroup()
                                                .addGroup(contentPaneLayout.createParallelGroup()
                                                        .addComponent(jRadioButtonECGraph, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                        .addComponent(jRadioButtonOGLGraph, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                                .addGap(4, 4, 4)))
                                .addGroup(contentPaneLayout.createParallelGroup()
                                        .addComponent(jComboBoxTerrain, GroupLayout.DEFAULT_SIZE, 45, Short.MAX_VALUE)
                                        .addComponent(jLabel4, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButtonStart, GroupLayout.PREFERRED_SIZE, 107, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButtonMulti, GroupLayout.PREFERRED_SIZE, 107, GroupLayout.PREFERRED_SIZE)
                                .addContainerGap())
        );

        ButtonGroup buttonGroupGraphics = new ButtonGroup();
        buttonGroupGraphics.add(jRadioButtonECGraph);
        buttonGroupGraphics.add(jRadioButtonOGLGraph);

        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);
        initComponentsI18n();

        setSize(670, 440);
        setLocationRelativeTo(null);
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "PanelGraphics.title", "Dark Fortress Game"));
        jLabel1.setText(GuiI18nSettings.getString(bundle, "PanelGraphics.jLabel1.text", "Opad"));
        jLabel2.setText(GuiI18nSettings.getString(bundle, "PanelGraphics.jLabel2.text", "Name"));
        if (jTextFieldNom.getText() == null || jTextFieldNom.getText().isEmpty()) {
            jTextFieldNom.setText(GuiI18nSettings.getString(bundle, "PanelGraphics.jTextFieldNom.text", "Player 1"));
        }
        jLabel3.setText(GuiI18nSettings.getString(bundle, "PanelGraphics.jLabel3.text", "Choose graphics"));
        jRadioButtonECGraph.setText(GuiI18nSettings.getString(bundle, "PanelGraphics.jRadioButtonECGraph.text", "Empty Canvas"));
        jRadioButtonOGLGraph.setText(GuiI18nSettings.getString(bundle, "PanelGraphics.jRadioButtonOGLGraph.text", "Java OpenGL"));
        jLabel4.setText(GuiI18nSettings.getString(bundle, "PanelGraphics.jLabel4.text", "Level"));
        jComboBoxTerrain.setToolTipText(GuiI18nSettings.getString(bundle, "PanelGraphics.jComboBoxTerrain.toolTipText", ""));
        jButtonStart.setText(GuiI18nSettings.getString(bundle, "PanelGraphics.jButtonStart.text", "Start"));
        jButtonMulti.setText(GuiI18nSettings.getString(bundle, "PanelGraphics.jButtonMulti.text", "Multi"));
    }

    private void jButton1ActionPerformed(ActionEvent evt) {
        DarkFortressGUI df;
        if (jRadioButtonECGraph.isSelected()) {
            df = new DarkFortressGUI(EcDrawer.class);
        } else {
            df = new DarkFortressGUI(JoglDrawer.class);
        }

        int selectedIndex = jComboBoxTerrain.getSelectedIndex();

        if (selectedIndex < 0 || selectedIndex >= levelMenu.getLevel().length) {
            Logger.getAnonymousLogger().log(Level.INFO, "Error creating init Level");
        } else {
            levelMenu.setIndex(selectedIndex);
        }

        Class<Terrain> loadClass = levelMenu.loadClass();

        if (loadClass == null)
            throw new NullPointerException("classForSol == null");
        Player byName = null;
        try {
            byName = Player.getByName(jComboBoxNom.getSelectedItem().toString());
        } catch (Exception ex) {
        }

        Game game = new Game();

        assert byName != null;

        game.setCurrentPlayer(byName);

        df.setGame(game);

        df.setLevel(loadClass, game.getLocalPlayer());
    }

    private void jButtonMultiActionPerformed(ActionEvent evt) {
        MultiplayerSettingsDialog dialog = new MultiplayerSettingsDialog((Frame) this.getParent());
        dialog.setVisible(true);
        GameClient client = dialog.getClient();
        if (client != null) {
            MultiplayerDarkFortressGUI df;
            if (jRadioButtonECGraph.isSelected()) {
                df = new MultiplayerDarkFortressGUI(EcDrawer.class, client);
            } else {
                df = new MultiplayerDarkFortressGUI(JoglDrawer.class, client);
            }

            String mapName = client.getMapName();
            if (mapName == null) {
                mapName = one.empty3.apps.opad.server.MapCatalog.defaultMap();
            }
            Class<Terrain> terrainClass = one.empty3.apps.opad.server.MapCatalog.resolve(mapName);

            Player byName = null;
            try {
                byName = Player.getByName(jComboBoxNom.getSelectedItem().toString());
            } catch (Exception ex) {
            }

            Game game = new Game();
            if (byName != null) {
                game.setCurrentPlayer(byName);
            }
            df.setGame(game);

            df.setLevel(terrainClass, game.getLocalPlayer());
        }
    }

    private void formWindowClosed(WindowEvent evt) {
        System.exit(0);
    }

    /*__
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        FlatLightLaf.setup();

        EventQueue.invokeLater(new Runnable() {
            public void run() {
                PanelGraphics dialog = new PanelGraphics(new JFrame(), false);
                dialog.setVisible(true);
                Sounds.playMusic();
            }
        });
    }

    private JLabel jLabel1;
    private JLabel jLabel2;
    private JTextField jTextFieldNom;
    private JLabel jLabel3;
    private JRadioButton jRadioButtonECGraph;
    private JRadioButton jRadioButtonOGLGraph;
    private JLabel jLabel4;
    private JComboBox<String> jComboBoxTerrain;
    private JButton jButtonStart;
    private JButton jButtonMulti;
    JComboBox<String> jComboBoxNom;
}
