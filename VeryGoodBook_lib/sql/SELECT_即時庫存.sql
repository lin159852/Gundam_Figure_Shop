/*即時庫存查詢*/
SELECT id,name, 
             IFNULL(product_specs_colors.spec_name, IFNULL(product_specs.spec_name,"")) AS spec_name, 
             IFNULL(product_specs_colors.color_name,"") AS color_name, 
             IFNULL(product_specs_colors.spec_color_stock, IFNULL(product_specs.spec_stock, products.stock)) AS stock 
             FROM products 
                LEFT JOIN product_specs ON products.id=product_specs.product_id 
                    LEFT JOIN product_specs_colors ON products.id=product_specs_colors.product_id 
                    AND(product_specs.spec_name = product_specs_colors.spec_name OR product_specs_colors.spec_name="") 
                    WHERE products.id=? 
                    HAVING spec_name=? AND color_name=?;


SELECT id,name, 
             IFNULL(product_specs_colors.spec_name, IFNULL(product_specs.spec_name,"")) AS spec_name, 
             IFNULL(product_specs_colors.color_name,"") AS color_name, 
             IFNULL(product_specs_colors.spec_color_stock, IFNULL(product_specs.spec_stock, products.stock)) AS stock 
             FROM products 
                LEFT JOIN product_specs ON products.id=product_specs.product_id 
                    LEFT JOIN product_specs_colors ON products.id=product_specs_colors.product_id 
                    AND(product_specs.spec_name = product_specs_colors.spec_name OR product_specs_colors.spec_name="") 
                    WHERE products.id=9 
                    HAVING spec_name="特殊型" AND color_name="綠";