package dtu;

import dtu.application.services.CustomerApplicationServiceFactory;
import dtu.application.services.MerchantApplicationServiceFactory;

public class StartUp {
	public static void main(String[] args) throws Exception {
		new StartUp().startUp();
	}

	private void startUp() throws Exception {
		new CustomerApplicationServiceFactory().getService();
		new MerchantApplicationServiceFactory().getService();
	}
}
