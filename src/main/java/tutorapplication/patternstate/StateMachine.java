package tutorapplication.patternstate;

public interface StateMachine {
    void goNext();
    void goBack();
    void transition(AbstractState nextState);
    void run();
}

