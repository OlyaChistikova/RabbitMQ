package tests;
import helpers.SetupNetwork;
import org.testng.annotations.BeforeMethod;

public class BaseTest {

    @BeforeMethod
    public void setUp(){
        SetupNetwork.setupExchangeAndQueue();
        SetupNetwork.purgeQueue();
    }
}
