package local.vlad.dotcall;
public class GateTest {
    public static void main(String[] args) {
        assert !Gate.valid("ChatGPT");
        assert Gate.valid("Nova");
        for (String label : new String[]{"Call","Call Nova","Позвонить","Start a call","Pozovi"})
            assert Gate.call(label,"Nova");
        for (String label : new String[]{"Call Alex","End call","Voice","Allow","Mute","Microphone","Call history",""})
            assert !Gate.call(label,"Nova");
        Gate g = new Gate();
        assert !g.take(600,false,1,"a");
        assert !g.take(950,true,1,"a");
        assert !g.take(1300,true,2,"a");
        assert !g.take(1700,true,1,"a");
        assert !g.take(2100,true,1,"b");
        assert !g.take(2200,true,1,"b");
        assert g.take(2500,true,1,"b");
        assert !g.take(2900,true,1,"b");
        Gate late = new Gate();
        assert !late.take(7500,true,1,"a");
        assert !late.take(8000,true,1,"a");
        System.out.println("Selector and one-shot tests passed");
    }
}
