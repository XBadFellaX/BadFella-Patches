import java.util.*;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;

/** Compare premium-only to stock, or combined output to the GmsCore-only baseline. */
class BramsDexCheck {
    static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    static String line(Instruction i) {
        return i.getOpcode() + (i instanceof OneRegisterInstruction r ? " v" + r.getRegisterA() : "")
            + (i instanceof ReferenceInstruction r ? " " + r.getReference() : "")
            + (i instanceof WideLiteralInstruction l ? " " + l.getWideLiteral() : "")
            + (i instanceof OffsetInstruction o ? " " + o.getCodeOffset() : "");
    }

    static List<Instruction> instructions(Method m) {
        var list = new ArrayList<Instruction>();
        if (m.getImplementation() != null) m.getImplementation().getInstructions().forEach(list::add);
        return list;
    }

    static boolean reads(Instruction i, String field) {
        return i.getOpcode() == Opcode.SGET_BOOLEAN &&
            ((ReferenceInstruction)i).getReference().toString().equals(field);
    }

    static boolean containsRead(Method m, String field) {
        return instructions(m).stream().anyMatch(i -> reads(i, field));
    }

    public static void main(String[] args) throws Exception {
        var before = RemoteAtvDexCheck.classes(args[0]);
        var after = RemoteAtvDexCheck.classes(args[1]);
        // "Claim and keep all themes" adds the extension and hooks three methods on builds with server themes.
        var hooks = args[2].equals("2.0.12") ? Map.of(
            "LV1/A;->a([BI)Ly3/a;", "keep",
            "LW1/G;->A(Landroid/content/SharedPreferences;LW1/v;)LW1/v;", "claim",
            "LW1/y0;->p(LW1/y0;LV1/t;ZLjava/util/Set;)Z", "isTheme") : Map.<String, String>of();
        var hooked = new HashSet<String>();
        require(after.keySet().containsAll(before.keySet()), "Class removed");
        for (var name : after.keySet())
            require(before.containsKey(name) || !hooks.isEmpty() && (name.startsWith("Lapp/badfella/") ||
                name.startsWith("Lorg/lsposed/")), "Unexpected class added: " + name);
        var targets = new TreeMap<String, Long>();
        String pass, wallet, passOne = null;
        String status = "LM1/d;->a()Z", points = "LL1/u;->b(LL1/u;II)I";
        switch (args[2]) {
            case "1.5.29" -> { pass = "LD2/j;->H()Z"; wallet = "LQ1/V5;"; }
            case "1.5.30" -> { pass = "LD2/j;->H()Z"; wallet = "LQ1/j6;"; }
            case "1.5.44" -> { pass = "LD2/k;->B()Z"; wallet = "LQ1/Q6;"; passOne = "LQ1/i3;->e(Landroid/content/Context;)Z"; }
            case "1.5.49" -> { pass = "LD2/k;->B()Z"; wallet = "LQ1/Z6;"; passOne = "LQ1/j3;->e(Landroid/content/Context;)Z"; }
            case "2.0.12" -> { pass = "LW1/y0;->B()Z"; wallet = "Lb2/Va;"; passOne = "Lb2/V6;->f(Landroid/content/Context;)Z";
                status = "LX1/f;->a()Z"; points = "LW1/v;->b(LW1/v;II)I"; }
            default -> throw new AssertionError("Unreviewed stock version: " + args[2]);
        }
        targets.put(pass, 1L);
        if (passOne != null) targets.put(passOne, 1L);
        targets.put(status, 1L);
        targets.put(points, (long)Integer.MAX_VALUE);
        var walletMethods = (args[2].equals("1.5.44") || args[2].equals("1.5.49") || args[2].equals("2.0.12"))
            ? List.of("f", "g") : List.of("d", "e");
        for (var name : walletMethods)
            targets.put(wallet + "->" + name + "(Landroid/content/Context;I)J", (long)Integer.MAX_VALUE);
        for (var signature : List.of("checkLicense(Landroid/content/Context;)V",
                "initializeLicenseCheck()V", "scheduleAppShutdown()V"))
            targets.put("Lcom/pairip/licensecheck/LicenseClient;->" + signature, null);
        // The pass flag is whatever the stock getter reads; every read of it must be forced on.
        String passField = null;
        for (var c : before.values()) for (var m : c.getMethods())
            if (DexInventory.id(m).equals(pass)) for (var i : instructions(m))
                if (i.getOpcode() == Opcode.SGET_BOOLEAN) passField = ((ReferenceInstruction)i).getReference().toString();
        require(passField != null, "Pass flag read not found in " + pass);
        var seen = new HashSet<String>();
        int unchanged = 0, forced = 0;
        for (var name : before.keySet()) {
            var a = before.get(name); var b = after.get(name);
            require(a.getAccessFlags() == b.getAccessFlags() &&
                Objects.equals(a.getSuperclass(), b.getSuperclass()) &&
                a.getInterfaces().equals(b.getInterfaces()) && a.getAnnotations().equals(b.getAnnotations()) &&
                RemoteAtvDexCheck.fields(a, false).equals(RemoteAtvDexCheck.fields(b, false)),
                "Class metadata changed: " + name);
            var methods = new TreeMap<String, Method>();
            for (var m : a.getMethods()) methods.put(DexInventory.id(m), m);
            int count = 0;
            for (var m : b.getMethods()) {
                count++;
                String id = DexInventory.id(m);
                var old = methods.get(id);
                require(old != null && old.getAccessFlags() == m.getAccessFlags() &&
                    old.getAnnotations().equals(m.getAnnotations()) &&
                    old.getHiddenApiRestrictions().equals(m.getHiddenApiRestrictions()),
                    "Method metadata changed: " + id);
                if (targets.containsKey(id)) {
                    require(seen.add(id), "Duplicate target: " + id);
                    var ins = new ArrayList<Instruction>();
                    m.getImplementation().getInstructions().forEach(ins::add);
                    Long value = targets.get(id);
                    if (value == null) require(ins.getFirst().getOpcode() == Opcode.RETURN_VOID, id);
                    else {
                        boolean wide = m.getReturnType().equals("J");
                        require(ins.getFirst().getOpcode() == (wide ? Opcode.CONST_WIDE_32 :
                            value == 1 ? Opcode.CONST_4 : Opcode.CONST), "Wrong constant opcode: " + id);
                        require(((WideLiteralInstruction)ins.getFirst()).getWideLiteral() == value &&
                            ((OneRegisterInstruction)ins.getFirst()).getRegisterA() == 0 &&
                            ins.get(1).getOpcode() == (wide ? Opcode.RETURN_WIDE : Opcode.RETURN) &&
                            ((OneRegisterInstruction)ins.get(1)).getRegisterA() == 0,
                            "Wrong return value: " + id);
                    }
                } else if (hooks.containsKey(id)) {
                    require(hooked.add(id), "Duplicate hook: " + id);
                    var x = instructions(old); var y = instructions(m);
                    int call = -1;
                    for (int i = 0; i < y.size(); i++)
                        if (line(y.get(i)).contains("Lapp/badfella/extension/brams/ThemeKeeper;->" + hooks.get(id) + "("))
                            call = i;
                    require(call >= 0, "Hook missing: " + id);
                    // isTheme is iget, invoke, move-result, if-eqz, return; the others are invoke, move-result.
                    boolean check = hooks.get(id).equals("isTheme");
                    y.subList(check ? call - 1 : call, check ? call + 4 : call + 2).clear();
                    require(x.size() == y.size() && old.getImplementation().getRegisterCount() ==
                        m.getImplementation().getRegisterCount(), "Hooked method resized: " + id);
                    for (int i = 0; i < x.size(); i++) {
                        // Branch offsets move around the inserted call.
                        if (x.get(i) instanceof OffsetInstruction) require(x.get(i).getOpcode() == y.get(i).getOpcode(), id);
                        else if (reads(x.get(i), passField)) {
                            require(y.get(i).getOpcode() == Opcode.CONST_16, "Flag read not forced: " + id);
                            forced++;
                        } else require(line(x.get(i)).equals(line(y.get(i))), "Hooked method changed: " + id);
                    }
                } else if (old.getImplementation() != null && containsRead(old, passField)) {
                    var x = instructions(old); var y = instructions(m);
                    require(x.size() == y.size() && old.getImplementation().getRegisterCount() ==
                        m.getImplementation().getRegisterCount(), "Flag reader resized: " + id);
                    for (int i = 0; i < x.size(); i++) {
                        if (reads(x.get(i), passField)) {
                            require(y.get(i).getOpcode() == Opcode.CONST_16 &&
                                ((WideLiteralInstruction)y.get(i)).getWideLiteral() == 1 &&
                                ((OneRegisterInstruction)y.get(i)).getRegisterA() ==
                                ((OneRegisterInstruction)x.get(i)).getRegisterA(), "Flag read not forced: " + id);
                            forced++;
                        } else require(line(x.get(i)).equals(line(y.get(i))), "Flag reader changed: " + id);
                    }
                } else {
                    var x = DexInventory.describe(old, Set.of());
                    var y = DexInventory.describe(m, Set.of());
                    x.put("params", old.getParameterTypes().stream().map(Object::toString).toList());
                    y.put("params", m.getParameterTypes().stream().map(Object::toString).toList());
                    require(x.equals(y), "Unrelated method changed: " + id);
                    unchanged++;
                }
            }
            require(count == methods.size(), "Method removed: " + name);
        }
        require(seen.equals(targets.keySet()), "Missing premium edits: " + seen);
        require(hooked.equals(hooks.keySet()), "Missing theme hooks: " + hooked);
        System.out.println("PASS: " + targets.size() + " exact premium edits, " + forced + " forced pass reads and " + unchanged + " unrelated methods retained");
    }
}
