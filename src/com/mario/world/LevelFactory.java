package com.mario.world;

import com.mario.audio.SoundManager;
import com.mario.model.collectibles.Coin;
import com.mario.model.enemies.Goomba;
import com.mario.model.enemies.Koopa;
import com.mario.model.tiles.BrickTile;
import com.mario.model.tiles.FlagpoleTile;
import com.mario.model.tiles.GroundTile;
import com.mario.model.tiles.PipeTile;
import com.mario.model.tiles.QuestionBlock;
import com.mario.model.tiles.Tile;

/**
 * Factory for building levels from readable ASCII tile maps.
 * Legend:
 *  '#' = Ground
 *  'B' = Brick block
 *  '?' = Question block (Coin)
 *  'M' = Question block (Super Mushroom)
 *  'C' = Floating Coin
 *  'G' = Goomba
 *  'K' = Koopa Troopa
 *  'P' = Pipe top (2 tiles wide)
 *  'p' = Pipe body (2 tiles wide)
 *  'F' = Flagpole base
 *  'S' = Player spawn
 */
public class LevelFactory {
    public static final int TOTAL_LEVELS = 2;

    public static Level createLevel(int levelNumber, SoundManager soundManager) {
        if (levelNumber == 2) {
            return buildFromMap("WORLD 1-2", true, LEVEL_2_MAP, soundManager);
        }
        return buildFromMap("WORLD 1-1", false, LEVEL_1_MAP, soundManager);
    }

    private static Level buildFromMap(String worldName, boolean underground, String[] rows, SoundManager soundManager) {
        int tileSize = Tile.TILE_SIZE;
        int cols = rows[0].length();
        int width = cols * tileSize;
        int height = rows.length * tileSize;

        double spawnX = 2 * tileSize;
        double spawnY = (rows.length - 4) * tileSize;

        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length(); c++) {
                if (rows[r].charAt(c) == 'S') {
                    spawnX = c * tileSize;
                    spawnY = r * tileSize;
                }
            }
        }

        Level level = new Level(worldName, underground, width, height, spawnX, spawnY, soundManager);

        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int c = 0; c < row.length(); c++) {
                char ch = row.charAt(c);
                double x = c * tileSize;
                double y = r * tileSize;

                switch (ch) {
                    case '#' -> {
                        boolean topLayer = (r == 0) || (rows[r - 1].charAt(c) != '#');
                        level.addTile(new GroundTile(x, y, topLayer, underground));
                    }
                    case 'B' -> level.addTile(new BrickTile(x, y, underground));
                    case '?' -> level.addTile(new QuestionBlock(x, y, QuestionBlock.RewardType.COIN));
                    case 'M' -> level.addTile(new QuestionBlock(x, y, QuestionBlock.RewardType.MUSHROOM));
                    case 'P' -> level.addTile(new PipeTile(x, y, true));
                    case 'p' -> level.addTile(new PipeTile(x, y, false));
                    case 'C' -> level.addCollectible(new Coin(x + 9, y + 7));
                    case 'G' -> level.addEnemy(new Goomba(x + 3, y + 6));
                    case 'K' -> level.addEnemy(new Koopa(x + 3, y - 4));
                    case 'F' -> level.addTile(new FlagpoleTile(x + 6, y - tileSize * 6, tileSize * 7));
                    default -> {
                        // Empty sky or spawn marker
                    }
                }
            }
        }

        return level;
    }

    // 14 rows x 84 cols (3360px wide x 560px tall)
    private static final String[] LEVEL_1_MAP = {
        "....................................................................................",
        "....................................................................................",
        "....................................................................................",
        ".....................CCC...................................CCC......................",
        "....................BB?BB.............B?B................BB?B?BB....................",
        "....................................................................................",
        "....................................................................................",
        "...........C...C..................................C..C..............................",
        ".........B?BMB?B..........?..........BBBB........BB?BB..........BB..................",
        "...................................................................B................",
        "......................P...................P........................BB...............",
        "..S............G......p.......G.....K.....p.......G...G......K.....BBB.......F......",
        "##################################...##########################...##################",
        "##################################...##########################...##################"
    };

    // Underground / Twilight stage
    private static final String[] LEVEL_2_MAP = {
        "####################################################################################",
        "....................................................................................",
        "....................................................................................",
        "....................................................................................",
        "..............CCC...................CCC......................CCC....................",
        "............BB?M?BB...............BB?B?BB..................BB?B?BB..................",
        "....................................................................................",
        "....................................................................................",
        "......C..C............BBBB........................BBBB................BB............",
        ".....BB?BB.......................P...................................BBB............",
        ".................................p........P.........................BBBB............",
        "..S.........G.....K........G.....p....G...p....K.....G......K......BBBBB.....F......",
        "######################...#############...################...########################",
        "######################...#############...################...########################"
    };
}
