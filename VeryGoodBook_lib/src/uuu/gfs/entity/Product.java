package uuu.gfs.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import uuu.gfs.exception.VGBDataInvalidException;

public class Product {
	private int id;                //PKey, AutoIncrement
	private String name;           //required, unique index, 1~60個字元
	private double unitPrice;      //required, >0
	private int stock;             //required, >=0
	private String photoUrl;       //optional
	private String category;       //required, 至少1個字元
	private String description;    //optional
	private LocalDate releaseDate; //required
	private Map<String, Spec> specsMap = null; //Lazing initializing
	//private List<Spec> specsList = new ArrayList<>(); //集合型態屬性不可直接用getter, setter generate，一開始就建立List物件; 如果一開始右邊給null那就是需要用時才建立物件
	//private List<Color> colorsList = new ArrayList<>(); //集合型態屬性不可直接用getter, setter generate，一開始就建立List物件; 如果一開始右邊給null那就是需要用時才建立物件
	private int colorCount;
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	public int getColorCount() {
		return colorCount;
	}
	public void setColorCount(int colorCount) {
		this.colorCount = colorCount;
	}

	//specsList的getter
	public List<Spec> getSpecsList() {
		//return specsList; //不得回傳正本，只能回傳複本
		//return new ArrayList<>(specsMap); //new一個新的集合參考至正本
		//return Collections.unmodifiableList(specsList); //或者可用unmodifiable正本，但就像上了護貝膠的文件內容難以修改，因此不推薦
		return new ArrayList<>(specsMap.values()); //只能回傳複本
	}
	
	//specsList的delegate method: isEmpty(), size()
	/**
	 * Spec的數量回傳int
	 * @return
	 */
	public int sizeOfSpecs() {
		return specsMap==null ? 0 : specsMap.size();
	}
	public boolean hasNoSpecs() {
		return specsMap==null ? true : specsMap.isEmpty();
	}
	//specsList的setter改成add, x(update, remove)
	public void addSpec(Spec spec) {
		if(spec==null) 
			throw new IllegalArgumentException("加入規格集合時，spec物件不得為null");
		if(specsMap==null) specsMap = new HashMap<>();
		specsMap.put(spec.getSpecName(), spec);
	}
	public Spec findSpec(String specName) {
		Spec spec = null;
		if(sizeOfSpecs()>0) {
			spec = specsMap.get(specName);
//			for(int i=0 ; i<specsList.size() ; i++) {
//				Spec theSpec = specsList.get(i);
//				if(theSpec.getClass().equals(specName)) {
//					spec = theSpec;
//					break;
//				}
//			}
		}
		return spec;
	}
	
	
	//colorsList的getter
//		public List<Color> getColorsList() {
			//return colorsList; //不得回傳正本，只能回傳複本
//			return new ArrayList<>(colorsList); //new一個新的集合參考至正本
			//return Collections.unmodifiableList(colorsList); //或者可用unmodifiable正本，但就像上了護貝膠的文件內容難以修改，因此不推薦
//		}
		
		//colorsList的delegate method: isEmpty(), size()
//		public int sizeOfColors() {
//			return colorsList==null ? 0 : colorsList.size();
//		}
//		public boolean hasNoColors() {
//			return colorsList==null ? true : colorsList.isEmpty();
//		}

		//colorsList的setter改成add, x(update, remove)
//		public void addColor(Color color) {
//			if(colorsList==null) colorsList = new ArrayList<>();
//			colorsList.add(color);
//		}
	
	
	
	public Product() {} //其實需要這個constructor，但不寫compiler會幫我做一隻。但如果自行編寫constructor的話compiler就不會給了，必須自己default回來
	/**
	 * 只能測試用
	 * @param id
	 * @param name
	 * @param unitPrice double型態
	 */
	public Product(int id, String name, double unitPrice) {
		//this.id = id;
		//this.name = name;
		//this.unitPrice = unitPrice;
		this.setId(id);
		this.setName(name);
		this.setUnitPrice(unitPrice);
	}
	/**
	 * 只能測試用
	 * @param id
	 * @param name
	 * @param unitPrice double型態
	 * @param stock
	 */
	public Product(int id, String name, double unitPrice, int stock) {
		//this.setId(id);
		//this.setName(name);
		//this.setUnitPrice(unitPrice);
		this(id, name, unitPrice);
		this.setStock(stock);
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		if (id>0) {
			this.id = id;
		} else {
			System.err.printf("你輸入的產品編號不正確: %s\n", id);
			throw new VGBDataInvalidException("你輸入的產品編號不正確");
		}
	}
	public String getName() {
		return name;
	}
	public void setName(String name) { // name的trim方法可以剔除輸入的空白，name物件屬於immutable所以trim完要再指派回給自己
		if(name!=null && (name=name.trim()).length()>0 && (name=name.trim()).length()<=60) {
			this.name = name;
		}else {
			System.err.printf("你輸入的產品名稱不正確: %s\n", name, (name=name.trim()).length());
			throw new VGBDataInvalidException("你輸入的產品名稱不正確");
		}
	}
	/**
	 * 查詢售價(即為定價)
	 * @return double型態的價格
	 */
	public double getUnitPrice() {
		return unitPrice;
	}
	/**
	 * 設定定價(即為售價)
	 * @param unitPrice
	 */
	public void setUnitPrice(double unitPrice) {
		if(unitPrice>0) {
			this.unitPrice = unitPrice;
		}else {
			System.err.printf("產品定價必須大於0: %s\n", unitPrice);
			throw new VGBDataInvalidException("產品定價必須大於0");
		}
	}
	public int getStock() {
		if(!this.hasNoSpecs()) {
			int sum = 0;
//			Collection<Spec> collection = specsMap.values();
//			Iterator<Spec> iterator = collection.iterator();
//			while(iterator.hasNext()) {
//				Spec spec = iterator.next();
//				sum = sum + spec.getStock();
//			} //Iterator搭配while迴圈
			
//			for(int i=0 ; i<sizeOfSpecs() ; i++) {
//				Spec spec = list.get(i);
//				sum = sum + spec.getStock();
//			} //for迴圈無法用在Collection和Map
			
			for(Spec spec:specsMap.values()) {
				sum = sum + spec.getStock();
			}
			
			return sum;
		}
		return stock;
	}
	public void setStock(int stock) {
		this.stock = stock;
		if(stock<5) {
			System.err.printf("產品庫存已經少於5，需補貨: %s\n", stock);
		}
	}
	public String getPhotoUrl() {
		return photoUrl;
	}
	public void setPhotoUrl(String photoUrl) {
		this.photoUrl = photoUrl;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public LocalDate getReleaseDate() {
		return releaseDate;
	}
	public void setReleaseDate(LocalDate releaseDate) {
		if (releaseDate != null) {
			this.releaseDate = releaseDate;
		} else {
			System.err.println("必須指定上架日期");
			throw new VGBDataInvalidException("必須指定上架日期");
		}
	}
	public void setReleaseDate(int year, int month, int day) {
		LocalDate date = LocalDate.of(year, month, day);
		this.setReleaseDate(date);
	}
	public void setReleaseDate(String dateString) {
		LocalDate date = LocalDate.parse(dateString);
		this.setReleaseDate(date);
	}
	
	@Override
	public String toString() {
		return this.getClass().getName()
				+ "產品 [編號=" + id 
				+ ",\n 名稱=" + name 
				+ ",\n 單價=" + unitPrice 
				+ ",\n 庫存=" + stock 
				+ ",\n 圖片網址=" + photoUrl 
				+ ",\n 分類=" + category 
				+ ",\n 介紹說明=" + description 
				+ ",\n 上架日期=" + releaseDate
				+ ",\n 規格清單" + specsMap 
				+ ",\n 顏色數量" + colorCount + "]";
	}
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + id;
		return result;
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Product other = (Product) obj;
		if (id != other.id)
			return false;
		return true;
	}
	@Override
	public Product clone() {
		Product p = new Product();
		p.id = this.id;
		p.name = this.name;
		
		return p;
	}
	
}
