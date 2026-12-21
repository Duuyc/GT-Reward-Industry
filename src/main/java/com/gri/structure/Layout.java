package com.gri.structure;

import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizon.structurelib.structure.StructureUtility;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.util.GTOreDictUnificator;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Each piece adds to the previous stage. Slices run front to back, rows top to bottom. */
public final class Layout {
    public static final char SOCKET = 'h';
    private static final int[] TIERS = {VoltageIndex.MV, VoltageIndex.HV, VoltageIndex.IV, VoltageIndex.LuV};
    public static final int STAGES = TIERS.length;

    private final Piece[] pieces;

    private Layout(Piece... pieces) {
        if (pieces.length != STAGES) {
            throw new IllegalArgumentException("Expected one structure per stage");
        }
        this.pieces = pieces;
    }

    /** Stage numbers are one-based in recipe metadata, tooltips and construction. */
    public static int requiredTier(int stage) {
        return TIERS[stage - 1];
    }

    public static int stageForTier(int tier) {
        int stage = STAGES;
        while (stage > 1 && tier < requiredTier(stage)) {
            stage--;
        }
        return stage;
    }

    public Piece stage(int stage) {
        return pieces[stage - 1];
    }

    public static Block steelBlock() {
        return Part.S.block;
    }

    public static int steelMeta() {
        return Part.S.meta;
    }

    public <T> void addTo(StructureDefinition.Builder<T> builder) {
        for (Piece piece : pieces) {
            // StructureLib normalizes the rows in place. Retain the originals for module checks.
            String[][] rows = new String[piece.shape.length][];
            for (int i = 0; i < rows.length; i++) {
                rows[i] = piece.shape[i].clone();
            }
            builder.addShape(piece.name, rows);
        }
        for (Part part : Part.values()) {
            builder.addElement(part.symbol, part.acceptsDyes()
                ? new DecorElement<T>(part) : StructureUtility.<T>ofBlock(part.block, part.meta));
        }
    }

    // The stored metadata is the default for hints. Only D, W and Y accept alternatives.
    enum Part {
        S(ItemList.Casing_SolidSteel),
        P(ItemList.Casing_Pipe_Steel),
        G(ItemList.Casing_Gearbox_Steel),
        B(GTOreDictUnificator.get(OrePrefixes.block, Materials.Brass, 1L)),
        D("stained_hardened_clay", 9),
        F("iron_block", 0),
        A("gold_block", 0),
        K("coal_block", 0),
        W("stained_glass", 9),
        Q("quartz_block", 0),
        Y("wool", 9),
        M(ItemList.Casing_MV),
        H(ItemList.Casing_HV),
        I(ItemList.Casing_IV),
        U(ItemList.Casing_LuV);

        final char symbol;
        final Block block;
        final int meta;

        Part(ItemList entry) {
            this(entry.getBlock(), entry.get(1).func_77960_j());
        }

        Part(String vanilla, int meta) {
            this(GameRegistry.findBlock("minecraft", vanilla), meta);
        }

        Part(ItemStack stack) {
            this(stack == null ? null : Block.func_149634_a(stack.func_77973_b()),
                stack == null ? -1 : stack.func_77960_j());
        }

        Part(Block block, int meta) {
            symbol = name().charAt(0);
            this.block = block;
            this.meta = meta;
            if (block == null || Block.func_149682_b(block) == 0 || meta < 0 || meta > 15) {
                throw new IllegalStateException("Invalid structure block " + symbol + "@" + meta);
            }
        }

        static final Block PLAIN_GLASS = GameRegistry.findBlock("minecraft", "glass");

        boolean acceptsDyes() {
            return this == D || this == W || this == Y;
        }

        boolean matches(Block actual, int damage) {
            if (actual == block) {
                return acceptsDyes() ? damage >= 0 && damage < 16 : damage == meta;
            }
            return this == W && actual == PLAIN_GLASS && damage == 0;
        }

        private static final Part[] TABLE = new Part[128];
        static {
            for (Part part : values()) {
                TABLE[part.symbol] = part;
            }
        }

        static Part forSymbol(char symbol) {
            return symbol < TABLE.length ? TABLE[symbol] : null;
        }
    }

    public static final class Piece {
        public final String name;
        public final int x;
        public final int y;
        public final int z;
        private final String[][] shape;

        private Piece(String name, int x, int y, int z, String[][] shape) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.shape = shape;
        }

        // An optional module must be fully loaded. Never force-load neighboring chunks.
        public boolean isComplete(World world, ExtendedFacing facing, int originX, int originY, int originZ) {
            int[] local = new int[3];
            int[] offset = new int[3];
            for (int depth = 0; depth < shape.length; depth++) {
                for (int row = 0; row < shape[depth].length; row++) {
                    String cells = shape[depth][row];
                    for (int column = 0; column < cells.length(); column++) {
                        char symbol = cells.charAt(column);
                        if (symbol == ' ') {
                            continue;
                        }
                        Part part = Part.forSymbol(symbol);
                        local[0] = column - x;
                        local[1] = row - y;
                        local[2] = depth - z;
                        facing.getWorldOffset(local, offset);
                        int wx = originX + offset[0];
                        int wy = originY + offset[1];
                        int wz = originZ + offset[2];
                        if (part == null || !world.func_72899_e(wx, wy, wz)
                            || !part.matches(world.func_147439_a(wx, wy, wz), world.func_72805_g(wx, wy, wz))) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }
    }

    // '~' marks the controller. Only T1 steel on the controller row is marked 'h'.
    public static final Layout MINT = new Layout(
        new Piece("stage0", 4, 12, 0, new String[][] {
            { "   BBB   ", "  BAAAB  ", "  BAKAB  ", "  BAAAB  ", "SS BBB SS", "         ", "         ", "         ", "         ", "         ", "SS     SS", "DDDDDDDDD", "hhhh~hhhh", "DDDDDDDDD" },
            { "  SDDDS  ", "  SD DS  ", "  S   S  ", "DDDD DDDD", "SSSSSSSSS", "SF     FS", "SF BBB FS", "SF     FS", "SF     FS", "SF BBB FS", "SSSSSSSSS", "DDDDDDDDD", "h hhhhh h", "DDDDDDDDD" },
            { "  SPPPS  ", "  S   S  ", "  S   S  ", "DDD   DDD", "SSSSSSSSS", "DD FFF DD", "DD BBB DD", "DD     DD", "DD     DD", "DD BBB DD", "SSSS SSSS", "D DDDDD D", "h hMMMh h", "DDDDDDDDD" },
            { "  SPPPS  ", "  S   S  ", "  S   S  ", "DDD   DDD", "SSSS SSSS", "PP F F PP", "PP BBB PP", "PP     PP", "PP     PP", "PP BBB PP", "SSSS SSSS", "D DDDDD D", "h hMMMh h", "DDDDDDDDD" },
            { "  SPPPS  ", "  S   S  ", "  S   S  ", "DDD   DDD", "SSSSSSSSS", "DD FFF DD", "DD BBB DD", "DD     DD", "DD     DD", "DD BBB DD", "SSSS SSSS", "D DDDDD D", "h hMMMh h", "DDDDDDDDD" },
            { "  SDDDS  ", "  SD DS  ", "  S   S  ", "DDDD DDDD", "SSSSSSSSS", "SF     FS", "SF BBB FS", "SF     FS", "SF     FS", "SF BBB FS", "SSSSSSSSS", "DDDDDDDDD", "h hhhhh h", "DDDDDDDDD" },
            { "   BBB   ", "  BAAAB  ", "  BAKAB  ", "  BAAAB  ", "SS BBB SS", "         ", "         ", "         ", "         ", "         ", "SS     SS", "DDDDDDDDD", "hhhhhhhhh", "DDDDDDDDD" }
        }),
        new Piece("stage1", 8, 2, -1, new String[][] {
            { "SSSS         SSSS", "DDDD         DDDD", "SGSS         SSGS", "DDDD         DDDD" },
            { "PPPP         PPPP", "DDDD         DDDD", "SHSS         SSHS", "DDDD         DDDD" },
            { "PPPP         PPPP", "DDDD         DDDD", "SHSS         SSHS", "DDDD         DDDD" },
            { "PPPP         PPPP", "DDDD         DDDD", "SHSS         SSHS", "DDDD         DDDD" },
            { "SSSS         SSSS", "DDDD         DDDD", "SGSS         SSGS", "DDDD         DDDD" }
        }),
        new Piece("stage2", 8, 9, -1, new String[][] {
            { "DDD           DDD", "                 ", "                 ", "                 ", "                 ", "                 ", "DDD           DDD" },
            { "DDDD         DDDD", "SSS           SSS", " F             F ", " F             F ", " F             F ", "SSS           SSS", "DDDD         DDDD" },
            { "DDDD         DDDD", "SSS           SSS", "SIS           SIS", "SIS           SIS", "SIS           SIS", "SSS           SSS", "DDDD         DDDD" },
            { "DDDD         DDDD", "SSS           SSS", " F             F ", " F             F ", " F             F ", "SSS           SSS", "DDDD         DDDD" },
            { "DDD           DDD", "                 ", "                 ", "                 ", "                 ", "                 ", "DDD           DDD" }
        }),
        new Piece("stage3", 8, 14, -1, new String[][] {
            { "                 ", "    DDDDDDDDD    ", "                 ", " DDDDD     DDDDD ", "SSSSSS     SSSSSS" },
            { "     SSSSSSS     ", "    DDDDDDDDD    ", "  SSSS     SSSS  ", " DDDDD     DDDDD ", "SSSSSS     SSSSSS" },
            { "     SPPPPPS     ", "    DUUUUUUUD    ", "  SSSS     SSSS  ", " DD  D     D  DD ", "SSSSSS     SSSSSS" },
            { "     SSSSSSS     ", "    DDDDDDDDD    ", "  SSSS     SSSS  ", " DDDDD     DDDDD ", "SSSSSS     SSSSSS" },
            { "                 ", "    DDDDDDDDD    ", "                 ", " DDDDD     DDDDD ", "SSSSSS     SSSSSS" }
        })
    );

    public static final Layout FABRICATOR = new Layout(
        new Piece("stage0", 4, 7, 0, new String[][] {
            { "         ", "         ", "  SSSSS  ", "  F   F  ", "  F   F  ", "  F   F  ", "DDDDDDDDD", "  hh~hh  ", "  DDDDD  " },
            { "         ", "  DDDDD  ", "  SSSSS  ", "  DWWWD  ", "  DWWWD  ", "  DWWWD  ", "GGPPPPPGG", "hhhhhhhhh", "DDDDDDDDD" },
            { "   SSS   ", "  DSSSD  ", "  SSSSS  ", "   DPD   ", "   FFF   ", "   QYQ   ", "KKKKKKKKK", "h hMMMh h", "DDDDDDDDD" },
            { "   PPP   ", "  DS SD  ", "  SS SS  ", "   D D   ", "   F F   ", "   QYQ   ", "KKKKKKKKK", "h hMMMh h", "DDDDDDDDD" },
            { "   SSS   ", "  DSSSD  ", "  SSSSS  ", "   DPD   ", "   FFF   ", "   QYQ   ", "KKKKKKKKK", "h hMMMh h", "DDDDDDDDD" },
            { "         ", "  DDDDD  ", "  SSSSS  ", "  DWWWD  ", "  DWWWD  ", "  DWWWD  ", "GGPPPPPGG", "hhhhhhhhh", "DDDDDDDDD" },
            { "         ", "         ", "  SSSSS  ", "  F   F  ", "  F   F  ", "  F   F  ", "DDDDDDDDD", "  hhhhh  ", "  DDDDD  " }
        }),
        new Piece("stage1", -5, 7, 0, new String[][] {
            { "       ", "       ", "SSSSS  ", "F   F  ", "F   F  ", "F   F  ", "DDDDDDD", "GSSSG  ", "DDDDD  " },
            { "       ", "DDDDD  ", "SSSSS  ", "DWWWD  ", "DWWWD  ", "DWWWD  ", "PPPPPGG", "SSSSSSS", "DDDDDDD" },
            { " SSS   ", "DSSSD  ", "SSSSS  ", " DPD   ", " Y Y   ", " Q Q   ", "KKKKKKK", "SHHHS S", "DDDDDDD" },
            { " PPP   ", "DS SD  ", "SS SS  ", " DPD   ", " Y Y   ", " Q Q   ", "KKKKKKK", "SHHHS S", "DDDDDDD" },
            { " SSS   ", "DSSSD  ", "SSSSS  ", " DPD   ", " Y Y   ", " Q Q   ", "KKKKKKK", "SHHHS S", "DDDDDDD" },
            { "       ", "DDDDD  ", "SSSSS  ", "DWWWD  ", "DWWWD  ", "DWWWD  ", "PPPPPGG", "SSSSSSS", "DDDDDDD" },
            { "       ", "       ", "SSSSS  ", "F   F  ", "F   F  ", "F   F  ", "DDDDDDD", "GSSSG  ", "DDDDD  " }
        }),
        new Piece("stage2", -12, 7, 0, new String[][] {
            { "       ", "       ", "SSSSS  ", "F   F  ", "F   F  ", "F   F  ", "DDDDDDD", "GSSSG  ", "DDDDD  " },
            { "       ", "DDDDD  ", "SSSSS  ", "DWWWD  ", "DWWWD  ", "DWWWD  ", "PPPPPGG", "SSSSSSS", "DDDDDDD" },
            { " SSS   ", "DSSSD  ", "SSSSS  ", " DPD   ", " YQY   ", " QQQ   ", "KKKKKKK", "SIIIS S", "DDDDDDD" },
            { " PPP   ", "DS SD  ", "SS SS  ", " D D   ", " YQY   ", " QQQ   ", "KKKKKKK", "SIIIS S", "DDDDDDD" },
            { " SSS   ", "DSSSD  ", "SSSSS  ", " DPD   ", " YQY   ", " QQQ   ", "KKKKKKK", "SIIIS S", "DDDDDDD" },
            { "       ", "DDDDD  ", "SSSSS  ", "DWWWD  ", "DWWWD  ", "DWWWD  ", "PPPPPGG", "SSSSSSS", "DDDDDDD" },
            { "       ", "       ", "SSSSS  ", "F   F  ", "F   F  ", "F   F  ", "DDDDDDD", "GSSSG  ", "DDDDD  " }
        }),
        new Piece("stage3", -19, 7, 0, new String[][] {
            { "       ", "       ", "SSSSS  ", "F   F  ", "F   F  ", "F   F  ", "DDDDDDD", "GSSSG  ", "DDDDD  " },
            { "       ", "DDDDD  ", "SSSSS  ", "DWWWD  ", "DWWWD  ", "DWWWD  ", "PPPPPGG", "SSSSSSS", "DDDDDDD" },
            { " SSS   ", "DSSSD  ", "SSSSS  ", " DPD   ", " QYQ   ", " QYQ   ", "KKKKKKK", "SUUUS S", "DDDDDDD" },
            { " PPP   ", "DS SD  ", "SS SS  ", " D D   ", " YYY   ", " QYQ   ", "KKKKKKK", "SUUUS S", "DDDDDDD" },
            { " SSS   ", "DSSSD  ", "SSSSS  ", " DPD   ", " QYQ   ", " QYQ   ", "KKKKKKK", "SUUUS S", "DDDDDDD" },
            { "       ", "DDDDD  ", "SSSSS  ", "DWWWD  ", "DWWWD  ", "DWWWD  ", "PPPPPGG", "SSSSSSS", "DDDDDDD" },
            { "       ", "       ", "SSSSS  ", "F   F  ", "F   F  ", "F   F  ", "DDDDDDD", "GSSSG  ", "DDDDD  " }
        })
    );
}
