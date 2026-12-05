package ru.kpss111.improvedbackpacksaddon.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class PocketSizeTransformer implements IClassTransformer {
    private static final String ORIGINAL_ITEMS = "ru.poopycoders.improvedbackpacks.init.ModItems";
    private static final String ORIGINAL_BACKPACK = "ru.poopycoders.improvedbackpacks.items.ItemBackpack";
    private static final String ORIGINAL_RECIPES = "ru.poopycoders.improvedbackpacks.init.ModRecipes";
    private static final String ORIGINAL_CONFIG = "ru.poopycoders.improvedbackpacks.init.ModConfig";
    private static final String ORIGINAL_TILE = "ru.poopycoders.improvedbackpacks.tiles.TileEntityBackpack";
    private static final String ORIGINAL_GUI = "ru.poopycoders.improvedbackpacks.gui.GuiBackpack";
    private static final String ORIGINAL_CONTAINER = "ru.poopycoders.improvedbackpacks.inventory.containers.ContainerBackpack";
    private static final String ORIGINAL_BLOCK_CONTAINER = "ru.poopycoders.improvedbackpacks.inventory.containers.ContainerBlockBackpack";
    private static final String POCKET_DATA = "ru/kpss111/improvedbackpacksaddon/pocket/PocketData";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) return null;

        if (ORIGINAL_ITEMS.equals(transformedName)) return removeTierItems(basicClass);
        if (ORIGINAL_CONFIG.equals(transformedName)) return disableTierConfiguration(basicClass);
        if (ORIGINAL_RECIPES.equals(transformedName)) return replaceOriginalRecipes(basicClass);
        if (ORIGINAL_BACKPACK.equals(transformedName)) return patchBackpackItem(basicClass);
        if (ORIGINAL_TILE.equals(transformedName)) return patchPlacedBackpack(basicClass);
        if (ORIGINAL_GUI.equals(transformedName)) return patchBackpackGui(basicClass);
        if (ORIGINAL_CONTAINER.equals(transformedName)) return patchBackpackContainer(basicClass, 6, 7, 2);
        if (ORIGINAL_BLOCK_CONTAINER.equals(transformedName)) return patchBackpackContainer(basicClass, 5, 6, 2);
        return basicClass;
    }

    /** Replaces the original workbench recipe list; backpack recolouring recipes are no longer registered. */
    private byte[] replaceOriginalRecipes(byte[] original) {
        ClassNode type = readClass(original);
        boolean found = false;
        for (MethodNode method : type.methods) {
            if (!"init".equals(method.name) || !"()V".equals(method.desc)) continue;
            InsnList code = new InsnList();
            code.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "ru/kpss111/improvedbackpacksaddon/recipe/AddonRecipes",
                    "registerOriginalSmelting", "()V", false));
            code.add(new InsnNode(Opcodes.RETURN));
            replaceBody(method, code, 0, 0);
            found = true;
            break;
        }
        if (!found) {
            throw new IllegalStateException("Could not locate Improved Backpacks ModRecipes.init()");
        }
        return writeClass(type, false);
    }


    /** Forces the old tier ceiling to zero in memory, without modifying the original mod config file. */
    private byte[] disableTierConfiguration(byte[] original) {
        ClassNode type = readClass(original);
        boolean patched = false;
        for (MethodNode method : type.methods) {
            if (!"syncConfig".equals(method.name) || !"()V".equals(method.desc)) continue;
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; ) {
                AbstractInsnNode next = instruction.getNext();
                if (instruction.getOpcode() == Opcodes.RETURN) {
                    InsnList code = new InsnList();
                    code.add(new InsnNode(Opcodes.ICONST_0));
                    code.add(new FieldInsnNode(Opcodes.PUTSTATIC, type.name, "maxBackpackTier", "I"));
                    method.instructions.insertBefore(instruction, code);
                    patched = true;
                }
                instruction = next;
            }
        }
        if (!patched) {
            throw new IllegalStateException("Could not disable the original Improved Backpacks tier configuration");
        }
        return writeClass(type, false);
    }

    private byte[] patchBackpackItem(byte[] original) {
        ClassNode type = readClass(original);
        boolean sizePatched = false;
        boolean canUpgradePatched = false;

        for (MethodNode method : type.methods) {
            Type[] parameters = Type.getArgumentTypes(method.desc);
            Type result = Type.getReturnType(method.desc);
            if ("getInventorySize".equals(method.name) && parameters.length == 1
                    && parameters[0].getSort() == Type.OBJECT && result.getSort() == Type.INT) {
                InsnList code = new InsnList();
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, POCKET_DATA,
                        "calculateInventorySize", "(Ljava/lang/Object;)I", false));
                code.add(new InsnNode(Opcodes.IRETURN));
                replaceBody(method, code, 1, 1);
                sizePatched = true;
            } else if ("canBeUpgraded".equals(method.name) && parameters.length == 1
                    && parameters[0].getSort() == Type.OBJECT && result.getSort() == Type.BOOLEAN) {
                InsnList code = new InsnList();
                code.add(new InsnNode(Opcodes.ICONST_0));
                code.add(new InsnNode(Opcodes.IRETURN));
                replaceBody(method, code, 1, 1);
                canUpgradePatched = true;
            }
        }

        if (!sizePatched || !canUpgradePatched) {
            throw new IllegalStateException("Unsupported Improved Backpacks ItemBackpack implementation: size="
                    + sizePatched + ", canUpgrade=" + canUpgradePatched);
        }
        return writeClass(type, false);
    }

    private byte[] patchPlacedBackpack(byte[] original) {
        ClassNode type = readClass(original);
        type.fields.add(new FieldNode(Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC,
                "addonPocketData", "Lnet/minecraft/nbt/NBTTagCompound;", null, null));
        type.fields.add(new FieldNode(Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC,
                "addonRequiredSlots", "I", null, null));

        boolean sizePatched = false;
        boolean loadPatched = false;
        boolean tileReadPatched = false;
        boolean tileSyncReadPatched = false;
        boolean tileWritePatched = false;
        boolean itemExportPatched = false;
        boolean pickBlockPatched = false;
        boolean legacyTierReadPatched = false;

        for (MethodNode method : type.methods) {
            if ("func_70302_i_".equals(method.name) && "()I".equals(method.desc)) {
                InsnList code = new InsnList();
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, POCKET_DATA,
                        "calculateTileInventorySize", "(Ljava/lang/Object;)I", false));
                code.add(new InsnNode(Opcodes.IRETURN));
                replaceBody(method, code, 1, 1);
                sizePatched = true;
            } else if ("loadItemsFromBackpack".equals(method.name)
                    && "(Lnet/minecraft/item/ItemStack;)V".equals(method.desc)) {
                InsnList code = new InsnList();
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new VarInsnNode(Opcodes.ALOAD, 1));
                code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, POCKET_DATA,
                        "loadPlacedBackpack", "(Ljava/lang/Object;Ljava/lang/Object;)V", false));
                code.add(new InsnNode(Opcodes.RETURN));
                replaceBody(method, code, 2, 2);
                loadPatched = true;
            } else if (("readFirstSyncNBT".equals(method.name) || "readSyncNBT".equals(method.name))
                    && "(Lnet/minecraft/nbt/NBTTagCompound;)V".equals(method.desc)) {
                InsnList code = new InsnList();
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new VarInsnNode(Opcodes.ALOAD, 1));
                code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, POCKET_DATA,
                        "readTilePocketData", "(Ljava/lang/Object;Lnet/minecraft/nbt/NBTTagCompound;)V", false));
                method.instructions.insert(code);
                if ("readFirstSyncNBT".equals(method.name)) tileReadPatched = true;
                else tileSyncReadPatched = true;
            } else if ("writeSyncNBT".equals(method.name)
                    && "(Lnet/minecraft/nbt/NBTTagCompound;)Lnet/minecraft/nbt/NBTTagCompound;".equals(method.desc)) {
                AbstractInsnNode returnNode = findLastOpcode(method, Opcodes.ARETURN);
                if (returnNode != null) {
                    InsnList code = new InsnList();
                    code.add(new VarInsnNode(Opcodes.ALOAD, 1));
                    code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                    code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, POCKET_DATA,
                            "writeTilePocketData", "(Lnet/minecraft/nbt/NBTTagCompound;Ljava/lang/Object;)V", false));
                    method.instructions.insertBefore(returnNode, code);
                    tileWritePatched = true;
                }
            } else if ("exportToItemStack".equals(method.name)
                    && "()Lnet/minecraft/item/ItemStack;".equals(method.desc)) {
                AbstractInsnNode returnNode = findLastOpcode(method, Opcodes.ARETURN);
                if (returnNode != null) {
                    InsnList code = new InsnList();
                    code.add(new VarInsnNode(Opcodes.ALOAD, 1));
                    code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                    code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, POCKET_DATA,
                            "copyTilePocketDataToStack", "(Ljava/lang/Object;Ljava/lang/Object;)V", false));
                    method.instructions.insertBefore(returnNode, code);
                    itemExportPatched = true;
                }
            } else if ("getPickBlock".equals(method.name)
                    && "()Lnet/minecraft/item/ItemStack;".equals(method.desc)) {
                AbstractInsnNode returnNode = findLastOpcode(method, Opcodes.ARETURN);
                if (returnNode != null) {
                    InsnList code = new InsnList();
                    code.add(new InsnNode(Opcodes.DUP));
                    code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                    code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, POCKET_DATA,
                            "copyTilePocketDataToStack", "(Ljava/lang/Object;Ljava/lang/Object;)V", false));
                    method.instructions.insertBefore(returnNode, code);
                    pickBlockPatched = true;
                }
            } else if ("func_145839_a".equals(method.name)
                    && "(Lnet/minecraft/nbt/NBTTagCompound;)V".equals(method.desc)) {
                for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
                     instruction = instruction.getNext()) {
                    if (instruction instanceof FieldInsnNode) {
                        FieldInsnNode field = (FieldInsnNode) instruction;
                        if (field.getOpcode() == Opcodes.GETSTATIC
                                && "ru/poopycoders/improvedbackpacks/init/ModConfig".equals(field.owner)
                                && "maxBackpackTier".equals(field.name)) {
                            method.instructions.set(instruction, new IntInsnNode(Opcodes.BIPUSH, 5));
                            legacyTierReadPatched = true;
                        }
                    }
                }
            }
        }

        if (!sizePatched || !loadPatched || !tileReadPatched || !tileSyncReadPatched || !tileWritePatched
                || !itemExportPatched || !pickBlockPatched || !legacyTierReadPatched) {
            throw new IllegalStateException("Unsupported Improved Backpacks TileEntityBackpack implementation: size="
                    + sizePatched + ", itemLoad=" + loadPatched + ", read=" + tileReadPatched
                    + ", write=" + tileWritePatched + ", export=" + itemExportPatched
                    + ", pick=" + pickBlockPatched + ", legacyTier=" + legacyTierReadPatched);
        }
        return writeClass(type, false);
    }

    private byte[] patchBackpackGui(byte[] original) {
        ClassNode type = readClass(original);
        boolean fixedRows = false;
        boolean overlayHooked = false;
        for (MethodNode method : type.methods) {
            if ("(Lnet/minecraft/entity/player/EntityPlayer;Lru/poopycoders/improvedbackpacks/inventory/IBackpackInventory;Lnet/minecraft/inventory/Container;)V".equals(method.desc)) {
                fixedRows = roundRowsUp(method);
            } else if ("func_146976_a".equals(method.name) && "(FII)V".equals(method.desc)) {
                overlayHooked = addMissingSlotsRenderHook(type, method);
            }
        }
        if (!fixedRows || !overlayHooked) {
            throw new IllegalStateException("Could not patch backpack GUI: rows=" + fixedRows
                    + ", unusedSlotOverlay=" + overlayHooked);
        }
        return writeClass(type, false);
    }

    /**
     * Draws the add-on's 18x18 backing texture over unused cells in the final row.
     * Inventory size is read at runtime so config changes are reflected.
     */
    private static boolean addMissingSlotsRenderHook(ClassNode type, MethodNode method) {
        for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
             instruction = instruction.getNext()) {
            if (instruction.getOpcode() != Opcodes.RETURN) continue;

            InsnList hook = new InsnList();
            // GuiBackpack.func_146976_a calculates guiLeft/guiTop into locals 4/5
            // before drawing the static 1.12.2 background. Reuse those exact
            // coordinates instead of touching protected GuiContainer fields.
            hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
            hook.add(new FieldInsnNode(Opcodes.GETFIELD, type.name, "inventory",
                    "Lru/poopycoders/improvedbackpacks/inventory/IBackpackInventory;"));
            hook.add(new VarInsnNode(Opcodes.ILOAD, 4));
            hook.add(new VarInsnNode(Opcodes.ILOAD, 5));
            hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
            hook.add(new FieldInsnNode(Opcodes.GETFIELD, type.name, "inventoryRows", "I"));
            hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "ru/kpss111/improvedbackpacksaddon/gui/BackpackGuiOverlay",
                    "drawMissingSlots", "(Ljava/lang/Object;III)V", false));
            method.instructions.insertBefore(instruction, hook);
            return true;
        }
        return false;
    }

    private byte[] patchBackpackContainer(byte[] original, int rowLocal, int columnLocal, int inventoryLocal) {
        ClassNode type = readClass(original);
        boolean fixedRows = false;
        boolean fixedPartialRow = false;
        for (MethodNode method : type.methods) {
            if (!"<init>".equals(method.name)) continue;
            fixedRows = roundRowsUp(method);
            fixedPartialRow = limitSlotsToInventory(method, rowLocal, columnLocal, inventoryLocal);
            break;
        }
        if (!fixedRows || !fixedPartialRow) {
            throw new IllegalStateException("Could not patch original backpack container rows: "
                    + type.name + ", rows=" + fixedRows + ", partialSlots=" + fixedPartialRow);
        }
        return writeClass(type, false);
    }

    /** Changes integer division from size / 9 to (size + 8) / 9. */
    private static boolean roundRowsUp(MethodNode method) {
        for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
             instruction = instruction.getNext()) {
            if (instruction.getOpcode() != Opcodes.IDIV) continue;
            AbstractInsnNode divisor = previousCodeInstruction(instruction);
            if (divisor instanceof IntInsnNode && divisor.getOpcode() == Opcodes.BIPUSH
                    && ((IntInsnNode) divisor).operand == 9) {
                InsnList code = new InsnList();
                code.add(new IntInsnNode(Opcodes.BIPUSH, 8));
                code.add(new InsnNode(Opcodes.IADD));
                method.instructions.insertBefore(divisor, code);
                return true;
            }
        }
        return false;
    }

    /** Keeps the original nine-column layout and clips only the partial final row. */
    private static boolean limitSlotsToInventory(MethodNode method, int rowLocal,
                                                  int columnLocal, int inventoryLocal) {
        for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
             instruction = instruction.getNext()) {
            if (!(instruction instanceof JumpInsnNode) || instruction.getOpcode() != Opcodes.IF_ICMPGE) continue;
            AbstractInsnNode limit = previousCodeInstruction(instruction);
            AbstractInsnNode column = previousCodeInstruction(limit);
            if (!(limit instanceof IntInsnNode) || limit.getOpcode() != Opcodes.BIPUSH
                    || ((IntInsnNode) limit).operand != 9
                    || !(column instanceof VarInsnNode) || column.getOpcode() != Opcodes.ILOAD
                    || ((VarInsnNode) column).var != columnLocal) continue;

            // Keep the original `column >= 9` branch intact. The second branch
            // stops a partial final row when row * 9 + column reaches capacity.
            // Replacing the original comparison here would allow 18/27 columns
            // in earlier rows and create clickable slots outside the GUI texture.
            JumpInsnNode originalColumnLimit = (JumpInsnNode) instruction;
            InsnList capacityLimit = new InsnList();
            capacityLimit.add(new VarInsnNode(Opcodes.ILOAD, rowLocal));
            capacityLimit.add(new IntInsnNode(Opcodes.BIPUSH, 9));
            capacityLimit.add(new InsnNode(Opcodes.IMUL));
            capacityLimit.add(new VarInsnNode(Opcodes.ILOAD, columnLocal));
            capacityLimit.add(new InsnNode(Opcodes.IADD));
            capacityLimit.add(new VarInsnNode(Opcodes.ALOAD, inventoryLocal));
            capacityLimit.add(new MethodInsnNode(Opcodes.INVOKESTATIC, POCKET_DATA,
                    "calculateInventorySizeForStorage", "(Ljava/lang/Object;)I", false));
            capacityLimit.add(new JumpInsnNode(Opcodes.IF_ICMPGE, originalColumnLimit.label));
            method.instructions.insert(instruction, capacityLimit);
            return true;
        }
        return false;
    }

    /** Suppresses the old tier items before the original registry is populated. */
    private byte[] removeTierItems(byte[] original) {
        ClassNode type = readClass(original);
        boolean removedBlankRegistration = false;
        boolean removedUpgradeRegistration = false;
        boolean renderMethodReplaced = false;

        for (MethodNode method : type.methods) {
            if ("init".equals(method.name) && "()V".equals(method.desc)) {
                for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; ) {
                    AbstractInsnNode next = instruction.getNext();
                    if (instruction instanceof MethodInsnNode) {
                        MethodInsnNode call = (MethodInsnNode) instruction;
                        if (call.getOpcode() == Opcodes.INVOKESTATIC
                                && type.name.equals(call.owner) && "registerItem".equals(call.name)) {
                            AbstractInsnNode label = previousCodeInstruction(instruction);
                            AbstractInsnNode item = previousCodeInstruction(label);
                            if (label instanceof LdcInsnNode && item instanceof FieldInsnNode) {
                                String registryName = String.valueOf(((LdcInsnNode) label).cst);
                                String fieldName = ((FieldInsnNode) item).name;
                                if ("blank_upgrade".equals(registryName) && "BLANK_UPGRADE".equals(fieldName)) {
                                    method.instructions.remove(item);
                                    method.instructions.remove(label);
                                    method.instructions.remove(instruction);
                                    removedBlankRegistration = true;
                                } else if ("upgrade".equals(registryName) && "UPGRADE".equals(fieldName)) {
                                    method.instructions.remove(item);
                                    method.instructions.remove(label);
                                    method.instructions.remove(instruction);
                                    removedUpgradeRegistration = true;
                                }
                            }
                        }
                    }
                    instruction = next;
                }
            } else if ("registerRenders".equals(method.name) && "()V".equals(method.desc)) {
                InsnList renders = new InsnList();
                addOriginalItemRender(renders, type.name, "BACKPACK",
                        "Lru/poopycoders/improvedbackpacks/items/ItemBackpack;");
                addOriginalItemRender(renders, type.name, "BOUND_LEATHER", "Lnet/minecraft/item/Item;");
                addOriginalItemRender(renders, type.name, "TANNED_LEATHER", "Lnet/minecraft/item/Item;");
                addOriginalItemRender(renders, type.name, "ENDER_BACKPACK",
                        "Lru/poopycoders/improvedbackpacks/items/ItemEnderBackpack;");
                renders.add(new InsnNode(Opcodes.RETURN));
                replaceBody(method, renders, 1, 0);
                renderMethodReplaced = true;
            }
        }

        if (!removedBlankRegistration || !removedUpgradeRegistration || !renderMethodReplaced) {
            throw new IllegalStateException("Could not disable the original tier item registration: blank="
                    + removedBlankRegistration + ", upgrade=" + removedUpgradeRegistration
                    + ", renders=" + renderMethodReplaced);
        }
        return writeClass(type, true);
    }

    private static void addOriginalItemRender(InsnList code, String owner, String field, String descriptor) {
        code.add(new FieldInsnNode(Opcodes.GETSTATIC, owner, field, descriptor));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, owner, "registerItemRender",
                "(Lnet/minecraft/item/Item;)V", false));
    }

    private static ClassNode readClass(byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        return node;
    }

    private static void replaceBody(MethodNode method, InsnList instructions, int maxStack, int maxLocals) {
        method.instructions.clear();
        method.instructions.add(instructions);
        method.tryCatchBlocks.clear();
        method.localVariables = null;
        method.maxStack = maxStack;
        method.maxLocals = maxLocals;
    }

    private static AbstractInsnNode findLastOpcode(MethodNode method, int opcode) {
        for (AbstractInsnNode instruction = method.instructions.getLast(); instruction != null;
             instruction = instruction.getPrevious()) {
            if (instruction.getOpcode() == opcode) return instruction;
        }
        return null;
    }

    private static AbstractInsnNode previousCodeInstruction(AbstractInsnNode instruction) {
        AbstractInsnNode current = instruction == null ? null : instruction.getPrevious();
        while (current != null && (current.getType() == AbstractInsnNode.LABEL
                || current.getType() == AbstractInsnNode.LINE || current.getType() == AbstractInsnNode.FRAME)) {
            current = current.getPrevious();
        }
        return current;
    }

    private static AbstractInsnNode nextCodeInstruction(AbstractInsnNode instruction) {
        AbstractInsnNode current = instruction == null ? null : instruction.getNext();
        while (current != null && (current.getType() == AbstractInsnNode.LABEL
                || current.getType() == AbstractInsnNode.LINE || current.getType() == AbstractInsnNode.FRAME)) {
            current = current.getNext();
        }
        return current;
    }

    private static byte[] writeClass(ClassNode type, boolean recomputeMaxs) {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        type.accept(writer);
        return writer.toByteArray();
    }
}
