CREATE DEFINER=`pth`@`localhost` PROCEDURE test.`create_user`(
    IN p_username VARCHAR(50),
    IN p_email VARCHAR(255),
    IN p_password VARCHAR(255),
    IN p_is_active TINYINT(1),
    IN p_is_deleted TINYINT(1),
    IN p_created_at DATETIME,
    IN p_updated_at DATETIME,
    IN p_role_ids VARCHAR(255),
    out new_user_id bigint
    
)
BEGIN
    DECLARE role_id bigint default NULL;
    DECLARE role_exists INT DEFAULT 0;
    DECLARE role_id_x INT DEFAULT 1;
    DECLARE role_id_exists INT DEFAULT 0;

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	rollback;
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    START TRANSACTION;

    	INSERT INTO users (username, email, password, is_active, is_deleted, created_at, updated_at)
    	VALUES (p_username, p_email, p_password, p_is_active, p_is_deleted, p_created_at, p_updated_at);
   
       SET new_user_id = LAST_INSERT_ID();
   
       IF p_role_ids IS NOT NULL THEN
       
           	SET role_id_exists = LENGTH(p_role_ids) - LENGTH(REPLACE(p_role_ids, ',', '')) + 1;
       
        	SELECT COUNT(*) INTO role_exists
        	FROM roles
        	WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_role_ids, '\\s+', '')) > 0;
    
        	IF role_exists = role_id_exists THEN
            	WHILE role_id_x <= role_exists DO
                	SET role_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_role_ids, ',', role_id_x), ',', -1));
        
                	INSERT INTO user_roles (user_id, role_id) VALUES (new_user_id, role_id);
        
                	SET role_id_x = role_id_x + 1;
            	END WHILE;
           ELSE
               SET error_message = CONCAT('Some of your given role_ids ', '[', REGEXP_REPLACE(p_role_ids, '\\s+', ''), ']', ' not found');
              
               SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           END IF;
       
       END IF;    
    
    COMMIT;

END