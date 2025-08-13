import java.util.ArrayList;
import java.util.Scanner;

public class Main {
	static Scanner scanner = new Scanner(System.in);

	static final String USERNAME = "user";
	static final String PASSWORD = "1234";
	static int MAX_LOGIN_ATTEMPTS = 3;

	static double balance = 0;
	static double totalDepositAmount = 0;
	static double totalWithdrawAmount = 0;
	static double totalBillsPaidCount = 0;

	static ArrayList<Double> transactions = new ArrayList<>();

	static final double WITHDRAW_COMISSION_START_AMOUNT = 5000;
	static final double WITHDRAW_COMISSION_RATE = 0.02d;

	static final String[] ATM_OPERATIONS = {
			"1- Para Yatır",
			"2- Para Çek",
			"3- Bakiye Görüntüle",
			"4- Fatura Öde",
			"5- Çıkış",
	};

	static final String[] BILL_TYPES = {
			"1- Elektrik Faturası",
			"2- Su Faturası",
			"3- İnternet Faturası",
	};
	static final double[] BILL_DISCOUNT_RATES = {
			0.05d,
			0.03d,
			0.02d,
	};

	public static void main(String[] args) {
		startAtm();
	}

	public static void startAtm() {
		if (authenticateUser() == false)
			return;

		showATMMenu();
	}

	// Mandatory methods
	public static void deposit(double amount) {
		if (isAmountValid(amount) == false) {
			return;
		}

		System.out.println("Yatırılan tutar: " + amount);

		balance += amount;
		totalDepositAmount += amount;
		transactions.add(amount);

		System.out.println("Para yatırma işleminiz başarıyla gerçekleşmiştir!");
		showBalance();
	}

	public static void withdraw(double amount) {
		if (isAmountValid(amount) == false) {
			return;
		}

		double comission = amount >= WITHDRAW_COMISSION_START_AMOUNT ? amount * WITHDRAW_COMISSION_RATE : 0;
		double totalWithdrawCost = amount + comission;

		System.out.println("Çekilen tutar: " + amount);
		if (comission > 0) {
			System.out.println("Komisyon tutarı: " + comission);
		}

		if (canPay(totalWithdrawCost) == false) {
			return;
		}

		balance -= totalWithdrawCost;
		totalWithdrawAmount += totalWithdrawCost;
		transactions.add(-totalWithdrawCost);

		System.out.println("Para çekme işleminiz başarıyla gerçekleşmiştir!");
		showBalance();
	}

	public static void payBill(int billType, double amount) {
		int billIndex = billType - 1;
		double discount = amount * BILL_DISCOUNT_RATES[billIndex];
		double discountedBillAmount = amount - discount;

		System.out.println("Fatura tutarı: " + amount + " - İndirimli fatura tutarı: " + discountedBillAmount);

		if (canPay(discountedBillAmount) == false) {
			return;
		}

		balance -= discountedBillAmount;
		totalBillsPaidCount += 1;
		transactions.add(-discountedBillAmount);

		System.out.println("Fatura ödeme işleminiz başarıyla gerçekleşmiştir!");
		showBalance();
	}

	public static void printSummary() {
		System.out.println("Toplam yatırılan tutar: " + totalDepositAmount);
		System.out.println("Toplam çekilen tutar: " + totalWithdrawAmount);
		System.out.println("Toplam ödenen fatura sayısı: " + totalBillsPaidCount);

		printTransactions();
		showBalance();
	}

	// Other functions
	public static void showATMMenu() {

		int operationNumber;
		while (true) {
			showMenu(ATM_OPERATIONS, "ATM Menu");

			System.out.println("Lütfen işlem türü seçiniz:");
			operationNumber = scanner.nextInt();

			switch (operationNumber) {
				case 1 -> {
					depositOperation();
					printToMenuInfo();
				}
				case 2 -> {
					withdrawOperation();
					printToMenuInfo();
				}
				case 3 -> {
					showBalance();
					printToMenuInfo();
				}
				case 4 -> {
					payBillOperation();
					printToMenuInfo();
				}
				case 5 -> exitAtm();
				default -> printInvalidAction(operationNumber);
			}
		}
	}

	public static void depositOperation() {
		System.out.println("Yatırmak istediğiniz tutarı giriniz:");
		double depositAmount = scanner.nextDouble();

		deposit(depositAmount);
	}

	public static void withdrawOperation() {
		System.out.println("Çekmek istediğiniz tutarı giriniz:");
		double withdrawAmount = scanner.nextDouble();

		withdraw(withdrawAmount);
	}

	public static void payBillOperation() {
		showMenu(BILL_TYPES, "Fatura türleri");

		System.out.println("İşlem yapmak istediğiniz fatura türünü seçiniz:");
		int billTypeNumber = scanner.nextInt();
		if (billTypeNumber < 1 || billTypeNumber > BILL_TYPES.length) {
			printInvalidAction(billTypeNumber);
			return;
		}

		System.out.println("İşlem yapmak istediğiniz fatura tutarını giriniz:");
		double billAmount = scanner.nextDouble();
		if (isAmountValid(billAmount) == false) {
			return;
		}

		payBill(billTypeNumber, billAmount);
	}

	public static boolean authenticateUser() {
		boolean isLoggedIn = false;

		do {
			System.out.println("Kullanıcı adınızı giriniz:");
			String username = scanner.next();
			System.out.println("Şifrenizi giriniz:");
			String password = scanner.next();

			isLoggedIn = username.equals(USERNAME) && password.equals(PASSWORD);
			MAX_LOGIN_ATTEMPTS--;

			if (isLoggedIn) {
				System.out.println("Giriş başarılı! Hoşgeldiniz: " + username);
				break;
			} else {
				System.out.println(
						"Geçersiz kullanıcı adı veya şifre! Kalan giriş denemesi: "
								+ MAX_LOGIN_ATTEMPTS);
			}

		} while (isLoggedIn == false && MAX_LOGIN_ATTEMPTS > 0);

		if (MAX_LOGIN_ATTEMPTS <= 0) {
			System.out.println("Giriş denemesi sınırına ulaştınız. Sistem kapatılıyor!");
		}

		return isLoggedIn;
	}

	public static void showMenu(String[] menu, String menuTitle) {
		System.out.println("---- " + menuTitle + " ----");
		for (String item : menu) {
			System.out.println(item);
		}
	}

	public static void exitAtm() {
		System.out.println("Çıkış yapılıyor. İşlem özetiniz aşağıdaki şekildedir. İyi günler...");
		printSummary();
	}

	public static boolean isAmountValid(double amount) {
		if (amount <= 0) {
			printInvalidAmount(amount);
			return false;
		}

		return true;
	}

	public static boolean canPay(double amount) {
		if (balance >= amount) {
			return true;
		}

		printInsufficientFunds();
		return false;
	}

	public static void showBalance() {
		System.out.println("Bakiye: " + balance);
	}

	public static void printTransactions() {
		System.out.println("Hesap Özeti:");
		for (int i = 0; i < transactions.size(); i++) {
			double transaction = transactions.get(i);

			if (transaction > 0)
				System.out.println("+" + transaction);
			else
				System.out.println(transaction);
		}
	}

	public static void printInvalidAction(int value) {
		System.out.println("Hatalı seçim. Seçilen değer: " + value);
		System.out.println("Menü'ye dönülüyor...");
	}

	public static void printInvalidAmount(double amount) {
		System.out.println("Geçersiz değer girildi! Girilen değer: " + amount);
		System.out.println("Menü'ye dönülüyor...");
	}

	public static void printInsufficientFunds() {
		System.out.println("Yetersiz bakiye! Anlık toplam bakiye: " + balance + ". Menü'ye dönülüyor...");
	}

	public static void printToMenuInfo() {
		System.out.println("Menü'ye dönmek için ENTER'a basınız...");
		scanner.nextLine();
		scanner.nextLine();
	}

}