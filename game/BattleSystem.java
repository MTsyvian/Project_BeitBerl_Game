package game;

import model.characters.Character;
import model.items.Item;
import model.items.Potion;
import model.exceptions.InvalidActionException;
import model.exceptions.ItemNotFoundException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Comparator;

/**
 * מערכת הקרב של המשחק.
 * משתמשת ב-Queue לניהול תור הפעולות.
 */
public class BattleSystem {
    
    private Character player;
    private Character enemy;
    private Queue<BattleAction> actionQueue;
    private ArrayList<String> battleLog;
    private boolean battleEnded;
    private Character winner;
    
    public BattleSystem(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        this.actionQueue = new LinkedList<>();
        this.battleLog = new ArrayList<>();
        this.battleEnded = false;
        this.winner = null;
        
        logMessage("Battle started: " + player.getName() + " vs " + enemy.getName());
    }
    
    // ============================================================
    // TODO: ניהול תור פעולות (Queue Management)
    // ============================================================
    
    /**
     * TODO: מימוש queueAction
     * מוסיף פעולה לתור הפעולות.
     * 
     * @param action הפעולה להוספה
     * @throws InvalidActionException אם הקרב כבר הסתיים
     */
    public void queueAction(BattleAction action) throws InvalidActionException {
        actionQueue.add(action);
    }
    
    /**
     * TODO: מימוש queuePlayerAction
     * יוצר ומוסיף פעולה של השחקן.
     * 
     * @param actionType סוג הפעולה
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerAction(BattleAction.ActionType actionType) throws InvalidActionException {
        BattleAction action = new BattleAction(player, enemy, actionType);
        queueAction(action);
    }
    
    /**
     * TODO: מימוש queuePlayerItemAction
     * יוצר ומוסיף פעולה של שימוש בפריט.
     * 
     * @param itemName שם הפריט
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerItemAction(String itemName) throws InvalidActionException {
        BattleAction action = new BattleAction(player, enemy, BattleAction.ActionType.USE_ITEM, itemName);
        queueAction(action);
    }
    
    /**
     * TODO: מימוש generateEnemyAction
     * יוצר פעולה אקראית לאויב (AI פשוט).
     * - 60% התקפה רגילה
     * - 25% יכולת מיוחדת
     * - 15% הגנה
     * 
     * @return פעולת האויב
     */
    public BattleAction generateEnemyAction() {
        BattleAction.ActionType attack;
        int randomInRange = 1 + (int)(Math.random() * ((100 - 1) + 1));
        if(randomInRange <= 60){
            attack = BattleAction.ActionType.ATTACK;
        }
        else if(randomInRange >= 60 && randomInRange <= 85){
            attack = BattleAction.ActionType.SPECIAL;
        }
        else{
            attack = BattleAction.ActionType.DEFEND;
        }
        return new BattleAction(enemy, player, attack);
    }
    
    /**
     * TODO: מימוש processNextAction
     * מבצע את הפעולה הבאה בתור.
     * 
     * @return תיאור מה קרה, או null אם התור ריק
     */
    public String processNextAction() {
        if (actionQueue.isEmpty() || battleEnded) {
            return null;
        }

        BattleAction action = actionQueue.poll();
        Character actor = action.getActor();
        Character target = action.getTarget();
        String result = "";

        switch (action.getActionType()) {
            case ATTACK:
                int damage = executeAttack(actor, target);
                result = actor.getName() + " attacks for " + damage + " damage";
                break;
            case SPECIAL:
                boolean success = executeSpecialAbility(actor, target);
                result = actor.getName() + (success ? " uses special ability!" : " fail");
                break;
            case USE_ITEM:
                try {
                    boolean used = executeUseItem(actor, action.getItemName());
                    result = actor.getName() + (used ? " uses " + action.getItemName() : " fail");
                } catch (Exception e) {
                    result = actor.getName() + " dont find";
                }
                break;
            case DEFEND:
                executeDefend(actor);
                result = actor.getName() + " takes a defensive stance";
                break;
            case FLEE:
                boolean fled = executeFlee(actor);
                result = actor.getName() + (fled ? " success" : " failed");
                if (fled) {
                    battleEnded = true;
                }
                break;
        }

        checkBattleEnd();
        logMessage(result);
        return result;
    }
    
    /**
     * TODO: מימוש processAllActions
     * מבצע את כל הפעולות בתור עד שהוא מתרוקן או שהקרב נגמר.
     * 
     * @return רשימה של כל התיאורים של מה שקרה
     */
    public ArrayList<String> processAllActions() {
        ArrayList<String> acts = new ArrayList<>();
        while (!actionQueue.isEmpty() && !battleEnded) {
            String act = processNextAction();
            if (act != null) {
                acts.add(act);
            }
        }
        return acts;
    }
    
    // ============================================================
    // TODO: ביצוע פעולות (Action Execution)
    // ============================================================
    
    /**
     * TODO: מימוש executeAttack
     * מבצע התקפה רגילה.
     * 
     * @param attacker התוקף
     * @param defender המותקף
     * @return הנזק שנגרם
     */
    private int executeAttack(Character attacker, Character defender) {
        int d = attacker.calculateAttackDamage();
        defender.takeDamage(d);
        return d;
    }
    
    /**
     * TODO: מימוש executeSpecialAbility
     * מבצע יכולת מיוחדת.
     * 
     * @param actor המבצע
     * @param target היעד
     * @return true אם הצליח
     */
    private boolean executeSpecialAbility(Character actor, Character target) {
        boolean o =  actor.useSpecialAbility(target);
        return o;
    }
    
    /**
     * TODO: מימוש executeUseItem
     * משתמש בפריט.
     * 
     * @param actor המשתמש
     * @param itemName שם הפריט
     * @return true אם הצליח
     * @throws ItemNotFoundException אם הפריט לא נמצא
     */
    private boolean executeUseItem(Character actor, String itemName) 
            throws ItemNotFoundException {
        ArrayList<Item> inventory = actor.getInventory();
        for (Item item : inventory) {
            if (item.getName().equals(itemName)) {
                if (item instanceof Potion) {
                    Potion potion = (Potion) item;
                    if (potion.use(actor)) {
                        actor.pushRecentlyUsed(item);
                        return true;
                    }
                }
                return false;
            }
        }
        throw new ItemNotFoundException(itemName);
    }
    
    /**
     * TODO: מימוש executeDefend
     * מבצע פעולת הגנה - מפחית נזק בתור הבא ב-50%.
     * 
     * @param defender המגן
     */
    private void executeDefend(Character defender) {
        logMessage(defender.getName() + " id defending");
    }
    
    /**
     * TODO: מימוש executeFlee
     * מנסה לברוח מהקרב.
     * סיכוי הצלחה = 30% + (רמת שחקן - רמת אויב) * 5%
     * 
     * @param fleeing הבורח
     * @return true אם ההבריחה הצליחה
     */
    private boolean executeFlee(Character fleeing) {
        Character c;
        if(fleeing == player){
            c = enemy;
        }
        else{
            c = player;
        }
        double sic = 0.30 + (fleeing.getLevel() - c.getLevel()) * 0.05;
        sic = Math.max(0.1, Math.min(0.9, sic));
        return Math.random() < sic;
    }
    
    // ============================================================
    // TODO: בדיקת סיום קרב
    // ============================================================
    
    /**
     * TODO: מימוש checkBattleEnd
     * בודק אם הקרב הסתיים וקובע מנצח.
     */
    private void checkBattleEnd() {
        if (!player.isAlive()) {
            winner = enemy;
            battleEnded = true;
            logMessage(enemy.getName() + " wins the battle!");
        }
        if (!enemy.isAlive()) {
            winner = player;
            battleEnded = true;
            logMessage(player.getName() + " wins the battle!");
        }
    }
    
    // ============================================================
    // TODO: מיון פעולות לפי עדיפות (שימוש במחלקה אנונימית)
    // ============================================================
    
    /**
     * TODO: מימוש sortActionsByPriority
     * ממיין רשימת פעולות לפי עדיפות (גבוה לנמוך).
     * השתמש ב-Comparator כמחלקה אנונימית!
     * 
     * @param actions רשימת הפעולות למיון
     */
    public void sortActionsByPriority(ArrayList<BattleAction> actions) {
        actions.sort(new Comparator<BattleAction>() {
            public int compare(BattleAction a1, BattleAction a2) {
                return a2.getPriority() - a1.getPriority();
            }
        });
    }
    
    /**
     * TODO: מימוש getActionsFilteredBy
     * מסנן פעולות לפי תנאי מסוים.
     * השתמש בממשק פונקציונלי!
     * 
     * @param actions רשימת הפעולות
     * @param filter הפילטר (ממשק עם מתודת test)
     * @return רשימה מסוננת
     */
    public ArrayList<BattleAction> getActionsFilteredBy(ArrayList<BattleAction> actions, ActionFilter filter) {
        // TODO: Implement this method
        throw new UnsupportedOperationException("Not implemented yet");
    }
    
    /**
     * ממשק פונקציונלי לסינון פעולות.
     */
    public interface ActionFilter {
        boolean test(BattleAction action);
    }
    
    // ============================================================
    // Utility Methods
    // ============================================================
    
    private void logMessage(String message) {
        battleLog.add(message);
        System.out.println(message);
    }
    
    // Getters
    public Character getPlayer() {
        return player;
    }
    
    public Character getEnemy() {
        return enemy;
    }
    
    public boolean isBattleEnded() {
        return battleEnded;
    }
    
    public Character getWinner() {
        return winner;
    }
    
    public ArrayList<String> getBattleLog() {
        return new ArrayList<>(battleLog);
    }
    
    public int getQueueSize() {
        return actionQueue.size();
    }
    
    public boolean isQueueEmpty() {
        return actionQueue.isEmpty();
    }
}
