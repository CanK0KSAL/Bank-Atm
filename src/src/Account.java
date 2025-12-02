public class Account {
    private String CostumerName;
    private int Password;
    private int Balance;


public Account(String CostumerName,int Password, int Balance){
    this.CostumerName=CostumerName;
    this.Password=Password;
    this.Balance=Balance;
}

public String getCostumerName(){
    return CostumerName;
    }

public int getPassword(){
    return Password;
}

public int getBalance(){
    return Balance;
}
public void setBalance(int Balance){
    this.Balance=Balance;
}

public void deposit(int amount){
        this.Balance += amount;
    }

    @Override
    public String toString(){
        return CostumerName + " - Bakiyeniz: " + Balance;
    }
}
