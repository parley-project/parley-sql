package us.bringardner.parley.sql.config;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class TestEncoding {

	static String readFile(File file) throws IOException {
		byte data [] = new byte[(int)file.length()];
		DataInputStream in = new DataInputStream(new FileInputStream(file));
		in.readFully(data);
		in.close();
		return new String(data);
	}
	
	public static void main(String[] args) throws IOException {
		
		String d = "1234567890";
		String lc = "abcdefghijklmnopqrtsuvwxyz";
		String uc = lc.toUpperCase();
		String p = "`~!@#$%^&*()_-+= {[}]|\\:;\"'<,>.?/\t\r\n";

		String all = d+lc+uc+p;
		System.out.println("size="+all.length());
		for(int idx=0; idx < all.length(); idx++ ) {
			int ch = all.charAt(idx);
			if( ch > 127) {
				System.out.println("ch="+ch+" char="+(char)ch);
			}
		}
		
		String html = readFile(new File("/Users/clarencebringardner/Documents/sloeber-workspace/GardenControl/data/index.html"));
		System.out.println("html len="+html.length());
		for(int idx=0; idx < html.length(); idx++ ) {
			int ch = html.charAt(idx);
			if( ch > 127) {
				System.out.println("ch="+ch+" char="+(char)ch);
			}
		}
		System.out.println("127="+Integer.toBinaryString(128));
		System.out.println("255="+Integer.toBinaryString(255));
		int val = 0b111111;
		System.out.println("val="+val+" ="+Integer.toBinaryString(val));
		val = 98;
		System.out.println("val="+val+" ="+Integer.toBinaryString(val));
		
	}

}
