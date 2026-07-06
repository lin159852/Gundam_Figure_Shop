package uuu.gfs.entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ShoppingCart {
	private Customer member;
	private Map<CartItem, Integer> cartMap = new HashMap<>();
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	public Customer getMember() {
		return member;
	}
	public void setMember(Customer member) {
		this.member = member;
	}
	
	//cartMap屬性的getter
	//delegate methods
	/**
	 * 
	 * @return int 回傳購買了幾項產品
	 */
	public int size() {
		return cartMap.size();
	}
	public boolean isEmpty() {
		return cartMap.isEmpty();
	}
	/**
	 * 
	 * @param cartItem: 回傳指定cartItem的購買數量
	 * @return int 購買數量
	 */
	public int getQuantity(CartItem cartItem) {
		return cartMap.get(cartItem)==null?0:cartMap.get(cartItem);
	}
	/**
	 * 
	 * @param 指定的cartItem
	 * @return 該cartItem的售價 * 購買數量
	 */
	public double getAmount(CartItem cartItem) {
		return cartItem.getUnitPrice() * getQuantity(cartItem);
	}
	/**
	 * 
	 * @return 回傳cartItem清單
	 */
	public Set<CartItem> getCartItemSet() {
		//return cartMap.keySet(); //不得回傳正本
		return new HashSet<>(cartMap.keySet()); //應回傳集合的複本
	}
	//business methods
	/**
	 * 計算總購買件數
	 * @return int 加總各購物明細的購買數量
	 */
	public int getTotalQuantity() {
		int sum=0;
		if(this.size()>0) {
			for(Integer qty:cartMap.values()) {
				if(qty!=null) {
					sum = sum + (qty!=null?qty:0);
				}
			}
		}
		return sum;
	}
	/**
	 * 計算總金額
	 * @return int 加總各購物明細的小計金額後回傳
	 */
	public double getTotalAmount() {
		double sum=0;
		if(this.size()>0) {
			for(CartItem cartItem:cartMap.keySet()) {
				sum = sum + getAmount(cartItem);
			}
		}
		return sum;
	}
	
	//cartMap屬性的setter: add, update, remove
	/**
	 * 將欲購買產品明細加入購物車
	 * @param p
	 * @param spec
	 * @param color
	 * @param quantity
	 */
	public void add(Product p, Spec spec, Color color, int quantity) {
		if(p==null) throw new IllegalArgumentException("加入購物車時，產品不得為null");
		if(!p.hasNoSpecs() && spec==null) {
			String errMsg = String.format("產品(%s)必須選擇正確規格", p.getId());
			throw new IllegalArgumentException(errMsg);
		}else if(p.hasNoSpecs() && spec!=null) {
			spec=null;
		}
		if(p.getColorCount()>0 && color==null) {
			String errMsg = String.format("產品(%s-%s)必須選擇正確顏色", p.getId(), spec==null?"":spec.getSpecName());
			throw new IllegalArgumentException(errMsg);
		}else if(p.getColorCount()==0 && color!=null) {
			color=null;
		}
		CartItem item = new CartItem();
		item.setTheProduct(p);
		item.setTheSpec(spec);
		item.setTheColor(color);
		Integer prevQty = cartMap.get(item); //找出之前有無同一cartItem的購買數量
		if(prevQty!=null) {                  //若有則將之前的cartItem+quantity
			quantity = quantity + prevQty;
		}
		cartMap.put(item, quantity);
	}
	/**
	 * 修改購物明細
	 * @param cartItem: 要修改數量的購物明細
	 * @param value: 修改數量
	 * @return
	 */
	public void update(CartItem cartItem, Integer value) {
		cartMap.put(cartItem, value);
	}
	/**
	 * 刪除指定的購物明細
	 * @param cartItem: 要刪除的購物明細
	 */
	public void remove(CartItem cartItem) {
		cartMap.remove(cartItem);
	}
	@Override
	public String toString() {
		return this.getClass().getSimpleName() + "購物車[訂購人=" + member 
												+ ",\n 購物明細=" + cartMap + "]";
	}
		
}
