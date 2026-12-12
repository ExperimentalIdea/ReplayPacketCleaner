package com.experimentalidea.replaypacketcleaner.gui;

import com.experimentalidea.replaypacketcleaner.config.Configuration;
import com.experimentalidea.replaypacketcleaner.config.Option;
import com.experimentalidea.replaypacketcleaner.job.listener.EntityRemover;
import com.experimentalidea.replaypacketcleaner.protocol.DocumentationGenerator;
import com.experimentalidea.replaypacketcleaner.protocol.EntityType;
import com.experimentalidea.replaypacketcleaner.protocol.Protocol;
import com.experimentalidea.replaypacketcleaner.protocol.ProtocolDirectory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

/// Everything within the Entities tab of the GUI
public class EntitiesTabContent implements UIUpdater {

    public EntitiesTabContent(Configuration<Option> profile, ProtocolDirectory protocolDirectory) {
        Objects.requireNonNull(profile, "Provided profile cannot be null");
        Objects.requireNonNull(protocolDirectory, "Provided protocol directory cannot be null");
        this.configuration = profile;
        this.entityTypesCheckboxes = new EnumMap<>(EntityType.class);

        List<Protocol> protocols = protocolDirectory.getSupportedProtocols();
        int rpcOldestSupportVersion = protocols.getFirst().getProtocolVersion();
        int rpcNewestSupportVersion = protocols.getLast().getProtocolVersion();


        for (EntityType type : EntityType.values()) {
            if (type == EntityType.UNDEFINED) {
                continue;
            }

            List<DocumentationGenerator.SupportedRangeToken> tokenList = DocumentationGenerator.getSupportedVersionRange(protocols, type, false);

            // If the entity type is support in all protocols don't bother stating the supported Minecraft versions.
            if (tokenList.size() == 1) {
                DocumentationGenerator.SupportedRangeToken token = tokenList.getFirst();
                int newestSupportVersion = token.getEndingProtocol().getProtocolVersion();
                int oldestSupportVersion = token.getBeginningProtocol().getProtocolVersion();

                if (newestSupportVersion == rpcNewestSupportVersion && oldestSupportVersion == rpcOldestSupportVersion) {
                    this.entityTypesCheckboxes.put(type, new JCheckBox(DocumentationGenerator.formatedName(type)));
                    continue;
                }
            }

            // Otherwise provided supported version information.
            StringBuilder builder = new StringBuilder(48);
            builder.append(DocumentationGenerator.formatedName(type)).append(" (");

            for (int i = 0; i < tokenList.size(); i++) {
                DocumentationGenerator.SupportedRangeToken token = tokenList.get(i);
                int newestSupportVersion = token.getEndingProtocol().getProtocolVersion();
                int oldestSupportVersion = token.getBeginningProtocol().getProtocolVersion();

                String[] newestMCVersions = protocolDirectory.getProtocol(newestSupportVersion).getMCVersions();
                String newestSupportedMCVersion = newestMCVersions[newestMCVersions.length - 1];
                // All MC version numbers in RPC include the 3rd number. In an example of string "1.14.0", convert it to "1.14".
                if (newestSupportedMCVersion.endsWith(".0")) {
                    newestSupportedMCVersion = newestSupportedMCVersion.substring(0, newestSupportedMCVersion.length() - 2);
                }
                String oldestSupportedMCVersion = protocolDirectory.getProtocol(oldestSupportVersion).getMCVersions()[0];
                // All MC version numbers in RPC include the 3rd number. In an example of string "1.14.0", convert it to "1.14".
                if (oldestSupportedMCVersion.endsWith(".0")) {
                    oldestSupportedMCVersion = oldestSupportedMCVersion.substring(0, oldestSupportedMCVersion.length() - 2);
                }

                if (i > 1) {
                    builder.append(", ");
                }

                builder.append(oldestSupportedMCVersion);

                // If this is true, then this is the last token.
                if (newestSupportVersion == rpcNewestSupportVersion) {
                    builder.append("+");
                    break;
                }

                if (!newestSupportedMCVersion.equals(oldestSupportedMCVersion)) {
                    builder.append("-").append(newestSupportedMCVersion);
                }
            }

            builder.append(")");
            this.entityTypesCheckboxes.put(type, new JCheckBox(builder.toString()));
        }

        // Add listener and add to panel.
        TypeCheckBoxListener typeCheckBoxListener = new TypeCheckBoxListener(this);
        this.checkboxesPanel.setLayout(new GridLayout(0, 2));
        for (EntityType type : EntityType.values()) {
            if (type == EntityType.UNDEFINED) {
                continue;
            }
            JCheckBox checkBox = this.entityTypesCheckboxes.get(type);
            checkBox.addActionListener(typeCheckBoxListener);
            this.checkboxesPanel.add(checkBox);
        }
        this.scrollableCheckBoxPanel.getVerticalScrollBar().setUnitIncrement(16);

        this.actionDropdown.addActionListener(new ActionDropdownListener(this, this.actionDropdown));
        this.selectAllButton.addActionListener(new SelectAllButtonListener(this, true));
        this.deselectAllButton.addActionListener(new SelectAllButtonListener(this, false));

        this.updateUI();
    }


    private static final int ACTION_DROPDOWN_NONE = 0;
    private static final int ACTION_DROPDOWN_KEEP = 1;
    private static final int ACTION_DROPDOWN_DESTROY = 2;


    private JPanel entitiesTabPanel;

    private JComboBox<?> actionDropdown;

    private JButton selectAllButton;
    private JButton deselectAllButton;

    private JScrollPane scrollableCheckBoxPanel;
    private JPanel checkboxesPanel;
    private final Map<EntityType, JCheckBox> entityTypesCheckboxes;

    private JLabel numberCurrentlySelectedText;

    private final Configuration<Option> configuration;


    /// Update the GUI based on the current state of the Configuration.
    @Override
    public void updateUI() {
        // Typically will result in no changes, but must be updated in case the config is changed outside of this entities tab.
        int configurationDropdownSelectedIndex = this.selectedActionIndexFromConfiguration();
        if (this.actionDropdown.getSelectedIndex() != configurationDropdownSelectedIndex) {
            this.actionDropdown.setSelectedIndex(configurationDropdownSelectedIndex);
        }
        this.updateCheckboxesFromConfiguration();

        this.numberCurrentlySelectedText.setText(this.configuration.getStringArray(Option.ENTITIES_LIST).length + "/" + this.entityTypesCheckboxes.size() + " entity type(s) selected.");

        switch (this.actionDropdown.getSelectedIndex()) {
            case ACTION_DROPDOWN_NONE -> { // NONE - No actions to be taken on entities within the replay.
                this.enableCheckboxes(false);
            }
            case ACTION_DROPDOWN_KEEP -> { // KEEP - Only entities of the types selected will be kept.
                this.enableCheckboxes(true);
            }
            case ACTION_DROPDOWN_DESTROY -> { // DESTROY - Only entities of the types selected will be removed from the replay(s).
                this.enableCheckboxes(true);
            }
            default -> throw new IllegalStateException("Invalid action dropdown selected");
        }
    }

    private void updateCheckboxesFromConfiguration() {
        List<EntityType> selectedTypes = Arrays.stream(this.configuration.getStringArray(Option.ENTITIES_LIST)).map(EntityType::valueOf).toList();
        for (EntityType type : EntityType.values()) {
            if (type == EntityType.UNDEFINED) {
                continue;
            }
            this.entityTypesCheckboxes.get(type).setSelected(selectedTypes.contains(type));
        }
    }

    protected void updateConfigurationFromCheckboxes() {
        EntityType[] types = EntityType.values();
        List<String> typeStrings = new ArrayList<>(types.length);
        for (EntityType type : EntityType.values()) {
            if (type == EntityType.UNDEFINED) {
                continue;
            }
            if (this.entityTypesCheckboxes.get(type).isSelected()) {
                typeStrings.add(type.toString());
            }
        }
        this.configuration.set(Option.ENTITIES_LIST, typeStrings.toArray(new String[0]));
    }

    private void enableCheckboxes(boolean enabled) {
        this.selectAllButton.setEnabled(enabled);
        this.deselectAllButton.setEnabled(enabled);
        this.scrollableCheckBoxPanel.setEnabled(enabled);
        this.numberCurrentlySelectedText.setEnabled(enabled);
        for (EntityType type : EntityType.values()) {
            if (type == EntityType.UNDEFINED) {
                continue;
            }
            this.entityTypesCheckboxes.get(type).setEnabled(enabled);
        }
    }


    private int selectedActionIndexFromConfiguration() {
        EntityRemover.Action action = EntityRemover.Action.valueOf(this.configuration.getString(Option.ENTITIES_ACTION));
        return switch (action) {
            case NONE -> ACTION_DROPDOWN_NONE;
            case KEEP -> ACTION_DROPDOWN_KEEP;
            case DESTROY -> ACTION_DROPDOWN_DESTROY;
        };
    }

    private EntityRemover.Action fromIndex(int dropdownIndex) {
        return switch (dropdownIndex) {
            case ACTION_DROPDOWN_NONE -> EntityRemover.Action.NONE;
            case ACTION_DROPDOWN_KEEP -> EntityRemover.Action.KEEP;
            case ACTION_DROPDOWN_DESTROY -> EntityRemover.Action.DESTROY;
            default -> throw new IllegalStateException("Invalid dropdown index");
        };
    }

    public JPanel getEntitiesTabPanel() {
        return this.entitiesTabPanel;
    }


    private static class TypeCheckBoxListener implements ActionListener {

        private TypeCheckBoxListener(EntitiesTabContent entitiesTabContent) {
            this.entitiesTabContent = entitiesTabContent;
        }

        private final EntitiesTabContent entitiesTabContent;

        @Override
        public void actionPerformed(ActionEvent event) {
            this.entitiesTabContent.updateConfigurationFromCheckboxes();
            this.entitiesTabContent.updateUI();
        }
    }

    private static class SelectAllButtonListener implements ActionListener {

        private SelectAllButtonListener(EntitiesTabContent entitiesTabContent, boolean checkboxStateSelected) {
            this.entitiesTabContent = entitiesTabContent;
            this.checkboxStateSelected = checkboxStateSelected;
        }

        private final EntitiesTabContent entitiesTabContent;
        private final boolean checkboxStateSelected;

        @Override
        public void actionPerformed(ActionEvent event) {
            for (EntityType type : EntityType.values()) {
                if (type == EntityType.UNDEFINED) {
                    continue;
                }
                this.entitiesTabContent.entityTypesCheckboxes.get(type).setSelected(this.checkboxStateSelected);
            }
            this.entitiesTabContent.updateConfigurationFromCheckboxes();
            this.entitiesTabContent.updateUI();
        }
    }

    private static class ActionDropdownListener implements ActionListener {
        private ActionDropdownListener(EntitiesTabContent entitiesTabContent, JComboBox<?> actionDropdown) {
            this.entitiesTabContent = entitiesTabContent;
            this.actionDropdown = actionDropdown;
        }

        private final EntitiesTabContent entitiesTabContent;
        private final JComboBox<?> actionDropdown;

        @Override
        public void actionPerformed(ActionEvent e) {
            this.entitiesTabContent.configuration.set(Option.ENTITIES_ACTION, this.entitiesTabContent.fromIndex(this.actionDropdown.getSelectedIndex()).name());
            this.entitiesTabContent.updateUI();
        }
    }

}
