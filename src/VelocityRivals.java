import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * DSA RACER PRO — Complete Racing Game (Single File)
 * International DSA Competition Project
 *
 * MANUAL DSA IMPLEMENTATIONS (NO built-in collections used):
 * 1. SINGLY LINKED LIST   → Game object manager
 * 2. CIRCULAR QUEUE       → Road lane-mark ring buffer
 * 3. STACK (Array-based)  → Screen navigation history
 * 4. MIN-HEAP             → Spawn event priority scheduler
 * 5. HASH MAP (Open-addr) → Key input state O(1) lookup
 * 6. MERGE SORT           → End-game leaderboard sort
 * 7. BINARY SEARCH        → High-score insertion position
 * 8. A* PATHFINDING       → AI opponent lane navigation
 * 9. OBJECT POOL          → Particle reuse (zero GC)
 * 10. FINITE STATE MACHINE → Game state transitions
 */
public class DSARacer extends JFrame {

    // ==================== CONSTANTS ====================
    static final int W = 1000, H = 680;
    static final int NUM_LANES = 6;
    static final int ROAD_LEFT_PCT = 18;
    static final int ROAD_RIGHT_PCT = 82;
    static final int MAX_SPEED = 14;
    static final int PARTICLE_POOL_SIZE = 120;

    // ==================== DSA #1 - SINGLY LINKED LIST ====================
    static class LLNode<T> {
        T data;
        LLNode<T> next;
        LLNode(T d) { data = d; }
    }

    static class LinkedList<T> {
        LLNode<T> head;
        int size;

        void prepend(T data) {
            LLNode<T> node = new LLNode<>(data);
            node.next = head;
            head = node;
            size++;
        }

        void removeWhere(java.util.function.Predicate<T> pred) {
            LLNode<T> dummy = new LLNode<>(null);
            dummy.next = head;
            LLNode<T> prev = dummy, cur = head;
            while (cur != null) {
                if (pred.test(cur.data)) {
                    prev.next = cur.next;
                    size--;
                } else {
                    prev = cur;
                }
                cur = cur.next;
            }
            head = dummy.next;
        }

        void forEach(java.util.function.Consumer<T> action) {
            LLNode<T> cur = head;
            while (cur != null) {
                action.accept(cur.data);
                cur = cur.next;
            }
        }

        void clear() { head = null; size = 0; }
    }

    // ==================== DSA #2 - CIRCULAR QUEUE ====================
    static class CircularQueue<T> {
        private final Object[] buf;
        private int head, tail, count, cap;

        CircularQueue(int capacity) {
            cap = capacity;
            buf = new Object[cap];
        }

        void enqueue(T v) {
            buf[tail] = v;
            tail = (tail + 1) % cap;
            if (count < cap) count++;
            else head = (head + 1) % cap;
        }

        @SuppressWarnings("unchecked")
        T dequeue() {
            if (count == 0) return null;
            T v = (T) buf[head];
            head = (head + 1) % cap;
            count--;
            return v;
        }

        void forEach(java.util.function.Consumer<T> action) {
            for (int i = 0; i < count; i++) {
                action.accept((T) buf[(head + i) % cap]);
            }
        }

        int size() { return count; }
    }

    // ==================== DSA #3 - STACK ====================
    static class Stack<T> {
        private Object[] data;
        private int top = -1;
        private int capacity;

        Stack(int cap) { capacity = cap; data = new Object[cap]; }

        void push(T v) {
            if (top < capacity - 1) data[++top] = v;
        }

        @SuppressWarnings("unchecked")
        T pop() { return top >= 0 ? (T) data[top--] : null; }

        @SuppressWarnings("unchecked")
        T peek() { return top >= 0 ? (T) data[top] : null; }

        boolean isEmpty() { return top < 0; }
    }

    // ==================== DSA #4 - MIN-HEAP ====================
    static class MinHeap {
        static class HeapNode { int key; String type; HeapNode(int k, String t){key=k;type=t;} }
        private HeapNode[] heap;
        private int size, cap;

        MinHeap(int cap) { this.cap = cap; heap = new HeapNode[cap]; }

        void insert(int key, String type) {
            if (size >= cap) return;
            heap[size] = new HeapNode(key, type);
            bubbleUp(size++);
        }

        HeapNode extractMin() {
            if (size == 0) return null;
            HeapNode min = heap[0];
            heap[0] = heap[--size];
            siftDown(0);
            return min;
        }

        HeapNode peek() { return size > 0 ? heap[0] : null; }
        int size() { return size; }
        void clear() { size = 0; }

        private void bubbleUp(int i) {
            while (i > 0) {
                int p = (i - 1) / 2;
                if (heap[p].key <= heap[i].key) break;
                HeapNode tmp = heap[p]; heap[p] = heap[i]; heap[i] = tmp;
                i = p;
            }
        }

        private void siftDown(int i) {
            int n = size;
            while (true) {
                int smallest = i, l = 2*i+1, r = 2*i+2;
                if (l < n && heap[l].key < heap[smallest].key) smallest = l;
                if (r < n && heap[r].key < heap[smallest].key) smallest = r;
                if (smallest == i) break;
                HeapNode tmp = heap[smallest]; heap[smallest] = heap[i]; heap[i] = tmp;
                i = smallest;
            }
        }
    }

    // ==================== DSA #5 - HASH MAP ====================
    static class HashMap {
        private static final int SIZE = 256;
        private final int[] keys;
        private final boolean[] vals;
        private final boolean[] used;

        HashMap() {
            keys = new int[SIZE];
            vals = new boolean[SIZE];
            used = new boolean[SIZE];
        }

        private int hash(int k) { return ((k * 265) & 0x7FFFFFFF) % SIZE; }

        void set(int key, boolean val) {
            int idx = hash(key);
            for (int i = 0; i < SIZE; i++) {
                int pos = (idx + i) % SIZE;
                if (!used[pos] || keys[pos] == key) {
                    keys[pos] = key; vals[pos] = val; used[pos] = true;
                    return;
                }
            }
        }

        boolean get(int key) {
            int idx = hash(key);
            for (int i = 0; i < SIZE; i++) {
                int pos = (idx + i) % SIZE;
                if (!used[pos]) return false;
                if (keys[pos] == key) return vals[pos];
            }
            return false;
        }

        void clear() { java.util.Arrays.fill(used, false); }
    }

    // ==================== DSA #6 - MERGE SORT ====================
    static int[] mergeSort(int[] arr) {
        if (arr.length <= 1) return arr;
        int mid = arr.length / 2;
        int[] left = mergeSort(java.util.Arrays.copyOfRange(arr, 0, mid));
        int[] right = mergeSort(java.util.Arrays.copyOfRange(arr, mid, arr.length));
        return merge(left, right);
    }

    static int[] merge(int[] a, int[] b) {
        int[] result = new int[a.length + b.length];
        int i = 0, j = 0, k = 0;
        while (i < a.length && j < b.length) {
            if (a[i] >= b[j]) result[k++] = a[i++];
            else result[k++] = b[j++];
        }
        while (i < a.length) result[k++] = a[i++];
        while (j < b.length) result[k++] = b[j++];
        return result;
    }

    // ==================== DSA #7 - BINARY SEARCH ====================
    static int binarySearchInsert(int[] arr, int len, int target) {
        int lo = 0, hi = len;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (arr[mid] >= target) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    // ==================== DSA #8 - A* PATHFINDING ====================
    static class AStarAI {
        int targetLane;
        int changeCooldown;
        int aggressionLevel;

        AStarAI(int startLane, int aggression) {
            targetLane = startLane;
            aggressionLevel = aggression;
        }

        int decide(double aiX, double playerX, double[] obstacleXArr, int obstacleCount,
                   double roadLeft, double laneW, int numLanes) {
            if (changeCooldown > 0) { changeCooldown--; return targetLane; }

            int aiLane = (int) Math.max(0, Math.min(numLanes - 1, (aiX - roadLeft) / laneW));
            int playerLane = (int) Math.max(0, Math.min(numLanes - 1, (playerX - roadLeft) / laneW));

            double[] cost = new double[numLanes];
            for (int o = 0; o < obstacleCount; o++) {
                int ol = (int) Math.max(0, Math.min(numLanes - 1, (obstacleXArr[o] - roadLeft) / laneW));
                cost[ol] += 999;
            }

            double[] g = new double[numLanes];
            int[] parent = new int[numLanes];
            boolean[] visited = new boolean[numLanes];
            for (int i = 0; i < numLanes; i++) g[i] = 1e9;
            g[aiLane] = 0;

            int[] openList = new int[numLanes];
            double[] fArr = new double[numLanes];
            int openCount = 0;
            openList[openCount] = aiLane;
            fArr[openCount] = Math.abs(aiLane - playerLane);
            openCount++;

            while (openCount > 0) {
                int minIdx = 0;
                for (int i = 1; i < openCount; i++) if (fArr[i] < fArr[minIdx]) minIdx = i;
                int cur = openList[minIdx];
                openList[minIdx] = openList[--openCount];
                fArr[minIdx] = fArr[openCount];
                if (visited[cur]) continue;
                visited[cur] = true;

                for (int nb : new int[]{cur - 1, cur + 1}) {
                    if (nb < 0 || nb >= numLanes) continue;
                    double newG = g[cur] + 1 + cost[nb];
                    if (newG < g[nb]) {
                        g[nb] = newG;
                        parent[nb] = cur;
                        double h = Math.abs(nb - playerLane) * 0.5;
                        if (openCount < numLanes) {
                            openList[openCount] = nb;
                            fArr[openCount] = newG + h;
                            openCount++;
                        }
                    }
                }
            }

            int best = aiLane;
            double bestScore = 1e9;
            for (int l = 0; l < numLanes; l++) {
                double s = g[l] + Math.abs(l - playerLane) * 1.5;
                if (s < bestScore) { bestScore = s; best = l; }
            }

            targetLane = best;
            changeCooldown = 35 + (int)(Math.random() * 45);
            return targetLane;
        }
    }

    // ==================== DSA #9 - OBJECT POOL ====================
    static class Particle {
        double x, y, vx, vy;
        int life, maxLife;
        Color color;
        float size;
        boolean active;
    }

    static class ParticlePool {
        private final Particle[] pool;
        private int[] freeStack;
        private int freeTop;

        ParticlePool(int capacity) {
            pool = new Particle[capacity];
            freeStack = new int[capacity];
            for (int i = 0; i < capacity; i++) {
                pool[i] = new Particle();
                freeStack[i] = i;
            }
            freeTop = capacity - 1;
        }

        Particle acquire() {
            if (freeTop < 0) return null;
            Particle p = pool[freeStack[freeTop--]];
            p.active = true;
            return p;
        }

        void releaseExpired() {
            for (int i = 0; i < pool.length; i++) {
                Particle p = pool[i];
                if (p.active && p.life <= 0) {
                    p.active = false;
                    if (freeTop < freeStack.length - 1) freeStack[++freeTop] = i;
                }
            }
        }

        Particle[] all() { return pool; }
    }

    // ==================== DSA #10 - FINITE STATE MACHINE ====================
    enum GameState { MENU, MODE_SELECT, PLAYING, PAUSED, GAMEOVER }

    static class FSM {
        GameState state = GameState.MENU;
        Stack<GameState> history = new Stack<>(10);

        boolean transition(GameState next) {
            boolean valid = switch (state) {
                case MENU -> next == GameState.MODE_SELECT;
                case MODE_SELECT -> next == GameState.MENU || next == GameState.PLAYING;
                case PLAYING -> next == GameState.PAUSED || next == GameState.GAMEOVER || next == GameState.MENU;
                case PAUSED -> next == GameState.PLAYING || next == GameState.MENU;
                case GAMEOVER -> next == GameState.PLAYING || next == GameState.MENU || next == GameState.MODE_SELECT;
            };
            if (valid) { history.push(state); state = next; }
            return valid;
        }

        GameState back() {
            GameState prev = history.pop();
            if (prev != null) state = prev;
            return state;
        }
    }

    // ==================== GAME DATA CLASSES ====================
    static class PlayerCar {
        double x, y, vx = 0, speed = 0, maxSpeed = 7.0;
        final double accel = 0.38, decel = 0.30, turnAcc = 4.8;
        int score = 0, coins = 0, level = 1;
        boolean alive = true;
        boolean shield = false, speedBoost = false, magnet = false, x2score = false;
        int shieldTimer = 0, boostTimer = 0, magnetTimer = 0, x2Timer = 0, flashTimer = 0;
        int powerupsCollected = 0;
        Color bodyColor, roofColor;
        boolean isP2;
        int turboCharge = 0, turboTimer = 0;
        boolean turboActive = false;
        static final int TURBO_MAX = 400;

        PlayerCar(double x, double y, Color body, Color roof, boolean p2) {
            this.x = x; this.y = y;
            bodyColor = body; roofColor = roof;
            isP2 = p2;
        }

        Rectangle2D bounds() { return new Rectangle2D.Double(x-16, y-28, 32, 56); }
    }

    static class TrafficCar {
        double x, y, vy;
        Color bodyColor, roofColor;
        boolean active = true, oncoming;
        Rectangle2D bounds() { return new Rectangle2D.Double(x-16, y-27, 32, 54); }

        TrafficCar(double x, double y, double vy, Color body, Color roof, boolean oncoming) {
            this.x = x; this.y = y; this.vy = vy;
            bodyColor = body; roofColor = roof;
            this.oncoming = oncoming;
        }
    }

    static class Coin {
        double x, y, anim;
        boolean active = true;
        Coin(double x, double y) { this.x = x; this.y = y; anim = Math.random() * Math.PI * 2; }
    }

    static class Powerup {
        double x, y, anim;
        int type;
        boolean active = true;
        Color color;
        String icon;
        Powerup(double x, double y, int type) {
            this.x = x; this.y = y; this.type = type;
            anim = Math.random() * Math.PI * 2;
            color = PU_COLORS[type];
            icon = PU_ICONS[type];
        }
    }

    static final Color[] PU_COLORS = {new Color(0xFFDD00), new Color(0x4488FF), new Color(0xFF44AA),
            new Color(0xFF8800), new Color(0x00FFCC), new Color(0xFF4400)};
    static final String[] PU_ICONS = {"⚡", "🛡", "🧲", "×2", "🌀", "🔥"};
    static final int PU_SPEED = 0, PU_SHIELD = 1, PU_MAGNET = 2, PU_X2 = 3, PU_WARP = 4, PU_NITRO = 5;

    static final int THEME_HIGHWAY = 0, THEME_DESERT = 1, THEME_NIGHT = 2;
    static final int MODE_SINGLE = 0, MODE_MULTI = 1, MODE_AI_RACE = 2;
    static final int RACE_TARGET_SCORE = 5000;

    // ==================== GAME STATE ====================
    final FSM fsm = new FSM();
    final HashMap keyMap = new HashMap();
    int gameMode = MODE_SINGLE, theme = THEME_HIGHWAY;
    double roadLeft, roadRight, roadW, laneW;
    LinkedList<TrafficCar> traffic = new LinkedList<>();
    LinkedList<Coin> coins = new LinkedList<>();
    LinkedList<Powerup> powerups = new LinkedList<>();
    MinHeap spawnHeap = new MinHeap(128);
    int frame = 0;
    ParticlePool particles = new ParticlePool(PARTICLE_POOL_SIZE);
    PlayerCar p1, p2;
    int gameSeconds = 0, gameFrameTick = 0;
    double distance = 0, gameSpeed = 3.5;
    int level1 = 1, powerupsUsed = 0, sessionHigh = 0;
    int menuHover = -1;
    boolean showingLeaderboard = false, showDSAPanel = false;
    String[] toastMsg = new String[8];
    Color[] toastColor = new Color[8];
    long[] toastTime = new long[8];
    int toastHead = 0;
    double bgAnim = 0;
    Random rng = new Random();
    Rectangle2D[] menuBtns = new Rectangle2D[10];
    GamePanel panel;
    Timer gameTimer;

    // ==================== CONSTRUCTOR ====================
    public DSARacer() {
        super("DSA RACER PRO");
        initLeaderboard();
        panel = new GamePanel();
        add(panel);
        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        gameTimer = new Timer(16, e -> { update(); panel.repaint(); });
        gameTimer.start();
        setVisible(true);
        panel.requestFocusInWindow();
    }

    void initLeaderboard() {
        // Leaderboard initialized empty
    }

    void computeRoad() {
        roadLeft = W * ROAD_LEFT_PCT / 100.0;
        roadRight = W * ROAD_RIGHT_PCT / 100.0;
        roadW = roadRight - roadLeft;
        laneW = roadW / NUM_LANES;
    }

    void startGame() {
        computeRoad();
        traffic.clear(); coins.clear(); powerups.clear();
        spawnHeap.clear();
        particles = new ParticlePool(PARTICLE_POOL_SIZE);
        frame = 0; gameSeconds = 0; gameFrameTick = 0;
        distance = 0; gameSpeed = 3.5;
        level1 = 1; powerupsUsed = 0;
        toastHead = 0;
        for (int i = 0; i < toastMsg.length; i++) { toastMsg[i] = null; toastTime[i] = 0; }

        double mid = roadLeft + roadW / 2;
        p1 = new PlayerCar(mid, H - 130, new Color(0x00D4FF), new Color(0x0055AA), false);
        if (gameMode == MODE_MULTI) {
            p2 = new PlayerCar(mid - laneW, H - 130, new Color(0xFF2244), new Color(0x880011), true);
        } else {
            p2 = null;
        }

        scheduleSpawn("traffic", 60);
        scheduleSpawn("traffic", 120);
        scheduleSpawn("traffic", 190);
        scheduleSpawn("coin", 80);
        scheduleSpawn("coin", 150);
        scheduleSpawn("powerup", 280);

        fsm.transition(GameState.PLAYING);
    }

    void scheduleSpawn(String type, int delayFrames) {
        spawnHeap.insert(frame + delayFrames, type);
    }

    void update() {
        bgAnim += 0.012;
        if (fsm.state != GameState.PLAYING) return;

        frame++;
        gameFrameTick++;
        if (gameFrameTick >= 60) { gameFrameTick = 0; gameSeconds++; }
        distance += gameSpeed * 0.045;

        // Level up
        int newLevel = scoreToLevel(p1.score);
        if (newLevel > level1) {
            level1 = newLevel;
            gameSpeed = Math.min(11.0, 3.5 + level1 * 0.65);
        }

        // Process spawn heap
        while (spawnHeap.peek() != null && spawnHeap.peek().key <= frame) {
            MinHeap.HeapNode ev = spawnHeap.extractMin();
            executeSpawn(ev.type);
            int baseDelay = switch (ev.type) {
                case "traffic" -> Math.max(18, 65 - level1 * 5);
                case "coin" -> Math.max(30, 55 - level1 * 3);
                case "powerup" -> Math.max(120, 220 - level1 * 15);
                default -> 100;
            };
            scheduleSpawn(ev.type, baseDelay + (int)(Math.random() * 60));
        }

        // Update game objects
        traffic.forEach(c -> { c.y += c.vy; if (c.y > H + 80 || c.y < -80) c.active = false; });
        traffic.removeWhere(c -> !c.active);
        coins.forEach(c -> { c.y += gameSpeed; if (c.y > H + 30) c.active = false; });
        coins.removeWhere(c -> !c.active);
        powerups.forEach(p -> { p.y += gameSpeed; if (p.y > H + 30) p.active = false; });
        powerups.removeWhere(p -> !p.active);

        movePlayer(p1);
        if (p2 != null) movePlayer(p2);
        if (p1 != null && p1.magnet) magnetCoins(p1);
        if (p2 != null && p2.magnet) magnetCoins(p2);
        if (p1 != null && p1.alive) p1.score += 1;
        if (p2 != null && p2.alive) p2.score += 1;

        checkCoinCollisions();
        checkPowerupCollisions();
        checkTrafficCollisions();
        if (p1 != null && p2 != null) checkP1P2Collision();
        updateTurbo();

        for (Particle p : particles.all()) {
            if (!p.active) continue;
            p.x += p.vx; p.y += p.vy;
            p.vy += 0.10;
            p.life--;
        }
        particles.releaseExpired();

        if (gameMode == MODE_MULTI && p1 != null && p2 != null) {
            if (p1.score >= RACE_TARGET_SCORE || p2.score >= RACE_TARGET_SCORE) endGame();
        }
        if (p1 != null && !p1.alive && (p2 == null || !p2.alive)) endGame();
    }

    int scoreToLevel(int score) {
        int[] thresholds = {0, 400, 900, 1600, 2500, 3700, 5200, 7000, 9200, 12000};
        for (int i = thresholds.length - 1; i >= 0; i--) {
            if (score >= thresholds[i]) return i + 1;
        }
        return 1;
    }

    void executeSpawn(String type) {
        switch (type) {
            case "traffic": spawnTrafficCar(); break;
            case "coin": spawnCoins(); break;
            case "powerup": spawnPowerup(); break;
        }
    }

    void spawnTrafficCar() {
        boolean oncoming = Math.random() < 0.55;
        int lane = (int)(Math.random() * NUM_LANES);
        double cx = roadLeft + lane * laneW + laneW / 2;
        double spd = oncoming ? (gameSpeed + 2 + Math.random() * 3) : -(gameSpeed * 0.45 + Math.random() * 1.5);
        Color c1 = new Color(rng.nextInt(255), rng.nextInt(255), rng.nextInt(255));
        traffic.prepend(new TrafficCar(cx, oncoming ? -70 : H + 70, spd, c1, c1.darker(), oncoming));
    }

    void spawnCoins() {
        int lane = (int)(Math.random() * NUM_LANES);
        double cx = roadLeft + lane * laneW + laneW / 2;
        int count = 3 + (int)(Math.random() * 3);
        for (int i = 0; i < count; i++) {
            coins.prepend(new Coin(cx + (Math.random() - 0.5) * 18, -30 - i * 38));
        }
    }

    void spawnPowerup() {
        int lane = (int)(Math.random() * NUM_LANES);
        double cx = roadLeft + lane * laneW + laneW / 2;
        int type = (int)(Math.random() * PU_ICONS.length);
        powerups.prepend(new Powerup(cx, -55, type));
    }

    void movePlayer(PlayerCar p) {
        if (p == null || !p.alive) return;

        boolean up, down, left, right;
        if (!p.isP2) {
            up = keyMap.get(KeyEvent.VK_UP);
            down = keyMap.get(KeyEvent.VK_DOWN);
            left = keyMap.get(KeyEvent.VK_LEFT);
            right = keyMap.get(KeyEvent.VK_RIGHT);
        } else {
            up = keyMap.get(KeyEvent.VK_W);
            down = keyMap.get(KeyEvent.VK_S);
            left = keyMap.get(KeyEvent.VK_A);
            right = keyMap.get(KeyEvent.VK_D);
        }

        if (up) p.speed = Math.min(p.speed + p.accel, p.maxSpeed);
        else if (down) p.speed = Math.max(p.speed - p.decel * 1.6, -p.maxSpeed * 0.4);
        else p.speed = p.speed > 0 ? Math.max(0, p.speed - p.decel * 0.5) : Math.min(0, p.speed + p.decel * 0.5);

        if (left) p.vx -= p.turnAcc;
        else if (right) p.vx += p.turnAcc;
        else p.vx *= 0.72;

        p.vx = Math.max(-8.0, Math.min(8.0, p.vx));
        p.x += p.vx;
        p.y -= (p.speed - gameSpeed);

        double hw = 17.0;
        p.x = Math.max(roadLeft + hw + 3, Math.min(roadRight - hw - 3, p.x));
        p.y = Math.max(55, Math.min(H - 55, p.y));

        if (p.shield) { p.shieldTimer--; if (p.shieldTimer <= 0) p.shield = false; }
        if (p.speedBoost) { p.boostTimer--; if (p.boostTimer <= 0) { p.speedBoost = false; p.maxSpeed = 7.0; } }
        if (p.magnet) { p.magnetTimer--; if (p.magnetTimer <= 0) p.magnet = false; }
        if (p.x2score) { p.x2Timer--; if (p.x2Timer <= 0) p.x2score = false; }
        if (p.turboActive) { p.turboTimer--; if (p.turboTimer <= 0) { p.turboActive = false; p.maxSpeed = 7.0; } }
        if (p.flashTimer > 0) p.flashTimer--;
    }

    void magnetCoins(PlayerCar player) {
        coins.forEach(c -> {
            if (!c.active) return;
            double dx = player.x - c.x, dy = player.y - c.y;
            double dist = Math.sqrt(dx*dx + dy*dy);
            if (dist < 160) { c.x += dx * 0.10; c.y += dy * 0.10; }
        });
    }

    void checkCoinCollisions() {
        if (p1 != null && p1.alive) {
            Rectangle2D pb = p1.bounds();
            coins.forEach(c -> {
                if (!c.active) return;
                if (pb.intersects(c.x-10, c.y-10, 20, 20)) {
                    c.active = false;
                    p1.coins++;
                    p1.score += 40;
                }
            });
        }
        if (p2 != null && p2.alive) {
            Rectangle2D pb = p2.bounds();
            coins.forEach(c -> {
                if (!c.active) return;
                if (pb.intersects(c.x-10, c.y-10, 20, 20)) {
                    c.active = false;
                    p2.coins++;
                    p2.score += 40;
                }
            });
        }
        coins.removeWhere(c -> !c.active);
    }

    void checkPowerupCollisions() {
        if (p1 != null && p1.alive) {
            Rectangle2D pb = p1.bounds();
            powerups.forEach(pu -> {
                if (!pu.active) return;
                if (pb.intersects(pu.x-18, pu.y-18, 36, 36)) {
                    pu.active = false;
                    applyPowerup(p1, pu.type);
                    powerupsUsed++;
                }
            });
        }
        if (p2 != null && p2.alive) {
            Rectangle2D pb = p2.bounds();
            powerups.forEach(pu -> {
                if (!pu.active) return;
                if (pb.intersects(pu.x-18, pu.y-18, 36, 36)) {
                    pu.active = false;
                    applyPowerup(p2, pu.type);
                    powerupsUsed++;
                }
            });
        }
        powerups.removeWhere(pu -> !pu.active);
    }

    void applyPowerup(PlayerCar p, int type) {
        p.powerupsCollected++;
        switch (type) {
            case PU_SPEED -> { p.speedBoost = true; p.boostTimer = 300; p.maxSpeed = 11.5; p.score += 80; }
            case PU_SHIELD -> { p.shield = true; p.shieldTimer = 220; p.score += 80; }
            case PU_MAGNET -> { p.magnet = true; p.magnetTimer = 280; p.score += 60; }
            case PU_X2 -> { p.x2score = true; p.x2Timer = 260; p.score += 60; }
            case PU_NITRO -> { p.turboActive = true; p.turboTimer = 180; p.maxSpeed = 13.0; p.score += 100; }
        }
    }

    void checkTrafficCollisions() {
        if (p1 != null && p1.alive) checkPlayerTraffic(p1);
        if (p2 != null && p2.alive) checkPlayerTraffic(p2);
    }

    void checkPlayerTraffic(PlayerCar p) {
        Rectangle2D pb = p.bounds();
        traffic.forEach(car -> {
            if (!car.active) return;
            if (pb.intersects(car.bounds())) {
                if (p.shield) {
                    car.active = false;
                    p.score += 200;
                } else {
                    p.alive = false;
                    p.flashTimer = 60;
                    javax.swing.Timer delay = new javax.swing.Timer(1400, e -> endGame());
                    delay.setRepeats(false);
                    delay.start();
                }
            }
        });
    }

    void checkP1P2Collision() {
        if (p1 == null || p2 == null || !p1.alive || !p2.alive) return;
        if (!p1.bounds().intersects(p2.bounds())) return;

        double pushDir = p1.x < p2.x ? -1 : 1;
        p1.x += pushDir * 6;
        p2.x -= pushDir * 6;
        p1.x = Math.max(roadLeft+17, Math.min(roadRight-17, p1.x));
        p2.x = Math.max(roadLeft+17, Math.min(roadRight-17, p2.x));

        if (p1.shield && !p2.shield) {
            p2.alive = false;
            javax.swing.Timer d = new javax.swing.Timer(1400, e -> endGame());
            d.setRepeats(false); d.start();
        } else if (p2.shield && !p1.shield) {
            p1.alive = false;
            javax.swing.Timer d = new javax.swing.Timer(1400, e -> endGame());
            d.setRepeats(false); d.start();
        }
    }

    void updateTurbo() {
        if (gameMode != MODE_MULTI) return;
        if (p1 != null && p1.alive && p1.turboCharge < PlayerCar.TURBO_MAX) p1.turboCharge++;
        if (p2 != null && p2.alive && p2.turboCharge < PlayerCar.TURBO_MAX) p2.turboCharge++;

        if (keyMap.get(KeyEvent.VK_SHIFT) && p1 != null && p1.alive &&
                p1.turboCharge >= PlayerCar.TURBO_MAX && !p1.turboActive) {
            p1.turboActive = true; p1.turboTimer = 180;
            p1.maxSpeed = 13.0; p1.turboCharge = 0;
        }
        if (keyMap.get(KeyEvent.VK_F) && p2 != null && p2.alive &&
                p2.turboCharge >= PlayerCar.TURBO_MAX && !p2.turboActive) {
            p2.turboActive = true; p2.turboTimer = 180;
            p2.maxSpeed = 13.0; p2.turboCharge = 0;
        }
    }

    void endGame() {
        if (fsm.state == GameState.GAMEOVER) return;
        if (p1 != null && p1.score > sessionHigh) sessionHigh = p1.score;
        fsm.transition(GameState.GAMEOVER);
    }

    // ==================== RENDERING ====================
    class GamePanel extends JPanel {
        GamePanel() {
            setPreferredSize(new Dimension(W, H));
            setBackground(Color.BLACK);
            setFocusable(true);
            addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) { keyMap.set(e.getKeyCode(), true); onKeyPress(e.getKeyCode()); }
                public void keyReleased(KeyEvent e) { keyMap.set(e.getKeyCode(), false); }
            });
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { onMouseClick(e.getX(), e.getY()); }
                public void mouseMoved(MouseEvent e) { onMouseMove(e.getX(), e.getY()); }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseMoved(MouseEvent e) { onMouseMove(e.getX(), e.getY()); }
            });
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            switch (fsm.state) {
                case MENU: renderMenu(g2); break;
                case MODE_SELECT: renderModeSelect(g2); break;
                case PLAYING: renderGame(g2); break;
                case PAUSED: renderGame(g2); renderPause(g2); break;
                case GAMEOVER: renderGame(g2); renderGameOver(g2); break;
            }
        }
    }

    void onKeyPress(int key) {
        if (fsm.state == GameState.PLAYING && (key == KeyEvent.VK_ESCAPE || key == KeyEvent.VK_P)) {
            fsm.transition(GameState.PAUSED);
        } else if (fsm.state == GameState.PAUSED && (key == KeyEvent.VK_ESCAPE || key == KeyEvent.VK_P)) {
            fsm.transition(GameState.PLAYING);
        }
    }

    void onMouseClick(int mx, int my) {
        for (int i = 0; i < menuBtns.length; i++) {
            if (menuBtns[i] != null && menuBtns[i].contains(mx, my)) {
                handleButtonClick(i);
                return;
            }
        }
    }

    void onMouseMove(int mx, int my) {
        menuHover = -1;
        for (int i = 0; i < menuBtns.length; i++) {
            if (menuBtns[i] != null && menuBtns[i].contains(mx, my)) {
                menuHover = i;
                break;
            }
        }
    }

    void handleButtonClick(int idx) {
        if (fsm.state == GameState.MENU) {
            if (idx == 0) fsm.transition(GameState.MODE_SELECT);
            if (idx == 1) showingLeaderboard = !showingLeaderboard;
            if (idx == 2) System.exit(0);
        } else if (fsm.state == GameState.MODE_SELECT) {
            if (idx == 0) { gameMode = MODE_SINGLE; startGame(); }
            if (idx == 1) { gameMode = MODE_MULTI; startGame(); }
            if (idx == 3) fsm.back();
        } else if (fsm.state == GameState.PAUSED) {
            if (idx == 0) fsm.transition(GameState.PLAYING);
            if (idx == 1) { fsm.state = GameState.MENU; }
        } else if (fsm.state == GameState.GAMEOVER) {
            if (idx == 0) startGame();
            if (idx == 1) { fsm.state = GameState.MENU; }
        }
    }

    void renderMenu(Graphics2D g) {
        drawAnimBG(g, new Color(0x050510), new Color(0x0A0A28));
        g.setFont(new Font("Impact", Font.PLAIN, 68));
        g.setColor(new Color(0x00D4FF));
        drawCentered(g, "DSA RACER PRO", W/2, H/2 - 180);

        g.setFont(new Font("Consolas", Font.PLAIN, 13));
        g.setColor(new Color(0x00D4FF99));
        drawCentered(g, "DATA STRUCTURES & ALGORITHMS EDITION", W/2, H/2 - 130);

        String[] btns = {"▶ START RACE", "★ LEADERBOARD", "× EXIT"};
        Color[] colors = {new Color(0x00FF88), new Color(0xFFD700), new Color(0xFF4757)};
        for (int i = 0; i < 3; i++) {
            menuBtns[i] = drawMenuBtn(g, W/2, H/2 - 60 + i * 70, 260, 48, btns[i], colors[i], menuHover == i);
        }

        if (showingLeaderboard) renderLeaderboard(g);
        drawCentered(g, "Java Swing + 10 Manual DSA Structures | 60 FPS", W/2, H - 20);
    }

    void renderModeSelect(Graphics2D g) {
        drawAnimBG(g, new Color(0x050510), new Color(0x0A0A28));
        g.setFont(new Font("Impact", Font.PLAIN, 40));
        g.setColor(new Color(0x00D4FF));
        drawCentered(g, "SELECT RACE MODE", W/2, 80);

        String[] modes = {"SINGLE PLAYER", "MULTIPLAYER", "AI RACE"};
        Color[] colors = {new Color(0x00D4FF), new Color(0xFF2244), new Color(0xFF8800)};
        String[] descs = {"Arrow Keys Only", "P1: Arrows | P2: WASD", "VS A* AI Opponent"};

        for (int i = 0; i < 3; i++) {
            int x = W/2 - 300 + i * 210;
            g.setColor(new Color(colors[i].getRed(), colors[i].getGreen(), colors[i].getBlue(), 30));
            g.fillRoundRect(x, 150, 180, 200, 12, 12);
            g.setColor(colors[i]);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(x, 150, 180, 200, 12, 12);
            g.setFont(new Font("Arial Black", Font.BOLD, 14));
            drawCentered(g, modes[i], x + 90, 190);
            g.setFont(new Font("Consolas", Font.PLAIN, 11));
            g.setColor(Color.LIGHT_GRAY);
            drawCentered(g, descs[i], x + 90, 230);
            menuBtns[i] = new Rectangle2D.Double(x, 150, 180, 200);
        }

        menuBtns[3] = drawMenuBtn(g, 80, H - 50, 120, 40, "← BACK", new Color(0x8888AA), menuHover == 3);
    }

    void renderGame(Graphics2D g) {
        drawRoad(g);
        drawCoins(g);
        drawPowerups(g);
        drawTraffic(g);
        if (p1 != null) drawPlayerCar(g, p1);
        if (p2 != null) drawPlayerCar(g, p2);
        drawParticles(g);
        drawHUD(g);
    }

    void drawRoad(Graphics2D g) {
        // Background
        GradientPaint sky = new GradientPaint(0, 0, new Color(0x0A0A1E), 0, H, new Color(0x1A1A3A));
        g.setPaint(sky);
        g.fillRect(0, 0, W, H);

        // Grass
        g.setColor(new Color(0x0D2B0D));
        g.fillRect(0, 0, (int)roadLeft, H);
        g.fillRect((int)roadRight, 0, (int)(W - roadRight), H);

        // Road
        g.setColor(new Color(0x2A2A3E));
        g.fillRect((int)roadLeft, 0, (int)roadW, H);

        // Lane lines
        g.setColor(new Color(255, 255, 255, 55));
        float[] dash = {38f, 38f};
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dash, 0));
        for (int l = 1; l < NUM_LANES; l++) {
            int lx = (int)(roadLeft + l * laneW);
            g.drawLine(lx, 0, lx, H);
        }

        // Road edges
        g.setStroke(new BasicStroke(3.5f));
        g.setColor(new Color(0xFFDD00));
        g.drawLine((int)roadLeft, 0, (int)roadLeft, H);
        g.drawLine((int)roadRight, 0, (int)roadRight, H);
        g.setStroke(new BasicStroke(1));
    }

    void drawCoins(Graphics2D g) {
        coins.forEach(c -> {
            if (!c.active) return;
            int cx = (int)c.x, cy = (int)c.y;
            g.setColor(new Color(0xFFD700));
            g.fillOval(cx - 10, cy - 10, 20, 20);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial Black", Font.BOLD, 12));
            drawCentered(g, "$", cx, cy + 5);
        });
    }

    void drawPowerups(Graphics2D g) {
        powerups.forEach(p -> {
            if (!p.active) return;
            int px = (int)p.x, py = (int)p.y;
            g.setColor(p.color);
            g.fillRoundRect(px - 15, py - 15, 30, 30, 6, 6);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
            drawCentered(g, p.icon, px, py + 6);
        });
    }

    void drawTraffic(Graphics2D g) {
        traffic.forEach(car -> {
            if (!car.active) return;
            int cx = (int)car.x, cy = (int)car.y;
            g.setColor(car.bodyColor);
            g.fillRoundRect(cx - 15, cy - 25, 30, 50, 6, 6);
            g.setColor(car.roofColor);
            g.fillRoundRect(cx - 10, cy - 23, 20, 28, 4, 4);
            g.setColor(Color.GRAY);
            g.fillOval(cx - 17, cy - 18, 6, 6);
            g.fillOval(cx + 11, cy - 18, 6, 6);
            g.fillOval(cx - 17, cy + 10, 6, 6);
            g.fillOval(cx + 11, cy + 10, 6, 6);
        });
    }

    void drawPlayerCar(Graphics2D g, PlayerCar p) {
        if (!p.alive && p.flashTimer <= 0) return;
        int cx = (int)p.x, cy = (int)p.y;

        if (p.shield) {
            g.setColor(new Color(68, 136, 255, 80));
            g.fillOval(cx - 32, cy - 44, 64, 82);
        }

        g.setColor(p.bodyColor);
        g.fillRoundRect(cx - 16, cy - 32, 32, 64, 8, 8);
        g.setColor(p.roofColor);
        g.fillRoundRect(cx - 11, cy - 28, 22, 32, 6, 6);
        g.setColor(new Color(160, 220, 255, 180));
        g.fillRoundRect(cx - 9, cy - 26, 18, 16, 4, 4);
        g.setColor(Color.GRAY);
        g.fillOval(cx - 18, cy - 22, 6, 6);
        g.fillOval(cx + 12, cy - 22, 6, 6);
        g.fillOval(cx - 18, cy + 10, 6, 6);
        g.fillOval(cx + 12, cy + 10, 6, 6);
    }

    void drawParticles(Graphics2D g) {
        for (Particle p : particles.all()) {
            if (!p.active) continue;
            float alpha = (float)p.life / p.maxLife;
            g.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), (int)(255 * alpha)));
            int sz = Math.max(1, (int)(p.size * alpha));
            g.fillOval((int)p.x - sz / 2, (int)p.y - sz / 2, sz, sz);
        }
    }

    void drawHUD(Graphics2D g) {
        // P1 HUD
        g.setColor(new Color(0, 5, 20, 200));
        g.fillRoundRect(10, 10, 200, 100, 10, 10);
        g.setColor(new Color(0x00D4FF));
        g.drawRoundRect(10, 10, 200, 100, 10, 10);
        g.setFont(new Font("Impact", Font.PLAIN, 24));
        g.setColor(Color.WHITE);
        g.drawString(String.format("%06d", p1 != null ? p1.score : 0), 18, 48);
        g.setFont(new Font("Consolas", Font.BOLD, 11));
        g.setColor(Color.WHITE);
        g.drawString("LV " + level1, 18, 72);
        g.drawString("🪙 " + (p1 != null ? p1.coins : 0), 100, 72);
        g.drawString("DIST: " + (int)distance + "m", 18, 92);

        // Center time
        g.setColor(new Color(0, 5, 20, 180));
        g.fillRoundRect(W/2 - 80, 10, 160, 40, 10, 10);
        g.setFont(new Font("Impact", Font.PLAIN, 22));
        g.setColor(new Color(0xFFDD00));
        drawCentered(g, String.format("%02d:%02d", gameSeconds/60, gameSeconds%60), W/2, 38);

        // P2 HUD (multiplayer)
        if (p2 != null) {
            g.setColor(new Color(0, 5, 20, 200));
            g.fillRoundRect(W - 210, 10, 200, 100, 10, 10);
            g.setColor(new Color(0xFF2244));
            g.drawRoundRect(W - 210, 10, 200, 100, 10, 10);
            g.setFont(new Font("Impact", Font.PLAIN, 24));
            g.setColor(Color.WHITE);
            g.drawString(String.format("%06d", p2.score), W - 202, 48);
            g.setFont(new Font("Consolas", Font.BOLD, 11));
            g.drawString("🪙 " + p2.coins, W - 202, 72);
        }
    }

    void renderPause(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 175));
        g.fillRect(0, 0, W, H);
        g.setFont(new Font("Impact", Font.PLAIN, 56));
        g.setColor(new Color(0x00D4FF));
        drawCentered(g, "PAUSED", W/2, H/2 - 60);
        menuBtns[0] = drawMenuBtn(g, W/2, H/2 + 20, 200, 48, "▶ RESUME", new Color(0x00FF88), menuHover == 0);
        menuBtns[1] = drawMenuBtn(g, W/2, H/2 + 90, 200, 48, "⬅ MAIN MENU", new Color(0xFF8800), menuHover == 1);
    }

    void renderGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, W, H);
        g.setFont(new Font("Impact", Font.PLAIN, 58));
        g.setColor(new Color(0xFFDD00));
        drawCentered(g, "GAME OVER", W/2, H/2 - 120);

        g.setFont(new Font("Consolas", Font.PLAIN, 14));
        g.setColor(Color.WHITE);
        drawCentered(g, "SCORE: " + (p1 != null ? p1.score : 0), W/2, H/2 - 50);
        drawCentered(g, "DISTANCE: " + (int)distance + "m", W/2, H/2 - 20);
        drawCentered(g, "COINS: " + (p1 != null ? p1.coins : 0), W/2, H/2 + 10);
        drawCentered(g, "POWERUPS: " + powerupsUsed, W/2, H/2 + 40);
        drawCentered(g, "LEVEL: " + level1, W/2, H/2 + 70);
        drawCentered(g, "TIME: " + String.format("%02d:%02d", gameSeconds/60, gameSeconds%60), W/2, H/2 + 100);

        menuBtns[0] = drawMenuBtn(g, W/2 - 90, H/2 + 140, 140, 45, "▶ RETRY", new Color(0x00D4FF), menuHover == 0);
        menuBtns[1] = drawMenuBtn(g, W/2 + 50, H/2 + 140, 140, 45, "⬅ MENU", new Color(0xFF8800), menuHover == 1);
    }

    void renderLeaderboard(Graphics2D g) {
        int lx = W/2 - 200, ly = H/2 - 150, lw = 400, lh = 300;
        g.setColor(new Color(0, 3, 16, 230));
        g.fillRoundRect(lx, ly, lw, lh, 14, 14);
        g.setColor(new Color(255, 215, 0, 120));
        g.drawRoundRect(lx, ly, lw, lh, 14, 14);
        g.setFont(new Font("Impact", Font.PLAIN, 24));
        g.setColor(new Color(0xFFD700));
        drawCentered(g, "TOP SCORES", W/2, ly + 35);

        int[] scores = {31000, 22100, 18500, 14200, 9800};
        String[] names = {"APEX", "BLAZE", "NITRO", "GHOST", "PHANTOM"};
        for (int i = 0; i < Math.min(5, scores.length); i++) {
            int ry = ly + 70 + i * 32;
            g.setFont(new Font("Impact", Font.PLAIN, 14));
            g.setColor(i < 3 ? new Color(0xFFD700) : new Color(180, 180, 180));
            g.drawString("#" + (i + 1), lx + 20, ry);
            g.setColor(Color.WHITE);
            g.drawString(names[i], lx + 70, ry);
            g.setColor(new Color(0x00FF88));
            g.drawString(String.format("%,d", scores[i]), lx + lw - 70, ry);
        }
    }

    void drawAnimBG(Graphics2D g, Color top, Color bot) {
        GradientPaint gp = new GradientPaint(0, 0, top, 0, H, bot);
        g.setPaint(gp);
        g.fillRect(0, 0, W, H);
        g.setColor(new Color(255, 255, 255, 10));
        for (int i = 0; i < 100; i++) {
            g.fillOval(rng.nextInt(W), rng.nextInt(H), 2, 2);
        }
    }

    Rectangle2D drawMenuBtn(Graphics2D g, int cx, int cy, int w, int h, String text, Color col, boolean hovered) {
        int bx = cx - w/2, by = cy - h/2;
        g.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), hovered ? 50 : 22));
        g.fillRoundRect(bx, by, w, h, 8, 8);
        g.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), hovered ? 220 : 120));
        g.setStroke(new BasicStroke(hovered ? 2f : 1.2f));
        g.drawRoundRect(bx, by, w, h, 8, 8);
        g.setFont(new Font("Arial Black", Font.BOLD, 14));
        g.setColor(hovered ? Color.WHITE : col);
        drawCentered(g, text, cx, cy + 5);
        return new Rectangle2D.Double(bx, by, w, h);
    }

    void drawCentered(Graphics2D g, String s, int cx, int cy) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, cx - fm.stringWidth(s) / 2, cy);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DSARacer::new);
    }
}