package com.example.multiblocky.common.registry;

import com.example.multiblocky.machine.MachineDefinition;
import com.example.multiblocky.machine.MachineDefinitionRegistry;
import com.example.multiblocky.structure.MachineStructure;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * @deprecated 保留为兼容垫片。结构现在由 {@link MachineDefinitionRegistry} 管理。
 */
@Deprecated
public class StructureRegistry {

    /** @deprecated 请使用 {@link MachineDefinitionRegistry#load(File)} */
    @Deprecated
    public static void loadStructures(File configDir) {
        // 由 MachineDefinitionRegistry 负责，无需操作
    }

    /** @deprecated 请使用 {@link MachineDefinitionRegistry#get(String)} 后调用 {@link MachineDefinition#getStructure()} */
    @Deprecated
    public static MachineStructure getStructure(String id) {
        MachineDefinition def = MachineDefinitionRegistry.get(id);
        return def != null ? def.getStructure() : null;
    }

    /** @deprecated */
    @Deprecated
    public static Map<String, MachineStructure> getAllStructures() {
        Map<String, MachineStructure> result = new HashMap<String, MachineStructure>();
        for (Map.Entry<String, MachineDefinition> e : MachineDefinitionRegistry.getAll().entrySet()) {
            result.put(e.getKey(), e.getValue().getStructure());
        }
        return result;
    }
}
