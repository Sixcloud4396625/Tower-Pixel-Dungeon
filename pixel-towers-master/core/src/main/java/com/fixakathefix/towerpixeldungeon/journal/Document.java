/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.fixakathefix.towerpixeldungeon.journal;

import com.fixakathefix.towerpixeldungeon.SPDSettings;
import com.fixakathefix.towerpixeldungeon.messages.Messages;
import com.fixakathefix.towerpixeldungeon.sprites.ChiefRatSprite;
import com.fixakathefix.towerpixeldungeon.sprites.GoblinSprite;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSprite;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSpriteSheet;
import com.fixakathefix.towerpixeldungeon.sprites.ShopkeeperSprite;
import com.fixakathefix.towerpixeldungeon.sprites.TowerGuard1Sprite;
import com.fixakathefix.towerpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;

import java.util.Collection;
import java.util.LinkedHashMap;

public enum Document {
	
	ADVENTURERS_GUIDE(ItemSpriteSheet.GUIDE_PAGE, false),
	ALCHEMY_GUIDE(ItemSpriteSheet.ALCH_PAGE, false),
	SUMMONING_GUIDE(ItemSpriteSheet.SCROLL_SKULLS, false),

	INTROS(Icons.STAIRS, true),
	RK_LOG(ItemSpriteSheet.SEWER_PAGE, true),
	PRISONER(ItemSpriteSheet.PRISON_PAGE, true),
	DM_LOG(ItemSpriteSheet.CAVES_PAGE, true),
	COURTMAN(ItemSpriteSheet.CITY_PAGE, true),
	HALLS_KING(ItemSpriteSheet.HALLS_PAGE, true);
	
	Document( int sprite, boolean lore ){
		pageIcon = null;
		pageSprite = sprite;
		loreDocument = lore;
	}

	Document( Icons icon, boolean lore ){
		pageIcon = icon;
		pageSprite = 0;
		loreDocument = lore;
	}

	public static final int NOT_FOUND = 0;
	public static final int FOUND = 1;
	public static final int READ = 2;
	private LinkedHashMap<String, Integer> pagesStates = new LinkedHashMap<>();
	
	public boolean findPage( String page ) {
		if (pagesStates.containsKey(page) && pagesStates.get(page) == NOT_FOUND){
			pagesStates.put(page, FOUND);
			Journal.saveNeeded = true;
			return true;
		}
		return false;
	}

	public boolean findPage( int pageIdx ) {
		return findPage( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean deletePage( String page ){
		if (pagesStates.containsKey(page) && pagesStates.get(page) != NOT_FOUND){
			pagesStates.put(page, NOT_FOUND);
			Journal.saveNeeded = true;
			return true;
		}
		return false;
	}

	public boolean deletePage( int pageIdx ) {
		return deletePage( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean unreadPage( String page ){
		if (pagesStates.containsKey(page) && pagesStates.get(page) == READ){
			pagesStates.put(page, FOUND);
			Journal.saveNeeded = true;
			return true;
		}
		return false;
	}

	public boolean unreadPage( int pageIdx ) {
		return deletePage( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean isPageFound( String page ){
		return pagesStates.containsKey(page) && pagesStates.get(page) > NOT_FOUND;
	}

	public boolean isPageFound( int pageIdx ){
		return isPageFound( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean anyPagesFound(){
		for( Integer val : pagesStates.values()){
			if (val != NOT_FOUND){
				return true;
			}
		}
		return false;
	}

	public boolean allPagesFound(){
		for( Integer val : pagesStates.values()){
			if (val == NOT_FOUND){
				return false;
			}
		}
		return true;
	}

	public boolean readPage( String page ) {
		if (pagesStates.containsKey(page)){
			pagesStates.put(page, READ);
			Journal.saveNeeded = true;
			return true;
		}
		return false;
	}

	static void revealAll() {
		for (Document doc : values()) {
			for (String page : doc.pageNames()) {
				doc.readPage(page);
			}
		}
	}

	public boolean readPage( int pageIdx ) {
		return readPage( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean isPageRead( String page ){
		return pagesStates.containsKey(page) && pagesStates.get(page) == READ;
	}

	public boolean isPageRead( int pageIdx ){
		return isPageRead( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}

	public Collection<String> pageNames(){
		return pagesStates.keySet();
	}

	public int pageIdx(String name){
		int i = 0;
		for( String page : pagesStates.keySet()){
			if (page.equals(name)){
				return i;
			}
			i++;
		}
		return -1;
	}

	private int pageSprite;
	private Icons pageIcon;
	public Image pageSprite(){
		return pageSprite("");
	}

	public Image pageSprite(String page){
		if (this == SUMMONING_GUIDE && !page.isEmpty() && isPageFound(page)) {
			switch (page) {
				case "Food_Berry": return new ItemSprite(ItemSpriteSheet.BERRY);
				case "Food_Mystery": return new ItemSprite(ItemSpriteSheet.MEAT);
				case "Food_Stewed": return new ItemSprite(ItemSpriteSheet.STEWED);
				case "Food_Steak": return new ItemSprite(ItemSpriteSheet.STEAK);
				case "Food_Frozen": return new ItemSprite(ItemSpriteSheet.CARPACCIO);
				case "Food_Ration": return new ItemSprite(ItemSpriteSheet.OVERPRICED);
				case "Food_Blandfruit": return new ItemSprite(ItemSpriteSheet.BLANDFRUIT);
				case "Food_Pasty": return new ItemSprite(ItemSpriteSheet.PASTY);
				case "Food_Meat_Pie": return new ItemSprite(ItemSpriteSheet.MEAT_PIE);
				case "Weapon_Offering": return new ItemSprite(ItemSpriteSheet.SWORD);
				case "Armor_Offering": return new ItemSprite(ItemSpriteSheet.ARMOR_PLATE);
				case "Dwarf_Token": return new ItemSprite(ItemSpriteSheet.TOKEN);
				case "Pickaxe": return new ItemSprite(ItemSpriteSheet.PICKAXE);
				case "Elemental_Ambers": return new ItemSprite(ItemSpriteSheet.EMBER);
				case "Shard": return new ItemSprite(ItemSpriteSheet.SHARD);
				case "Gold_Ore": return new ItemSprite(ItemSpriteSheet.ORE);
				case "Skull": return new ItemSprite(ItemSpriteSheet.SKULL);
				case "Shattered_Pot": return new ItemSprite(ItemSpriteSheet.SHATTPOT);
				case "Wisp_of_Light": return new ItemSprite(ItemSpriteSheet.SCROLL_RECHARGE);
				case "Golem_Offering": return new ItemSprite(ItemSpriteSheet.EXOTIC_GOLEMS);
				case "Mirror_Image": return new ItemSprite(ItemSpriteSheet.SCROLL_MIRRORIMAGE);
				case "Demonic_Skull": return new ItemSprite(ItemSpriteSheet.EXOTIC_DEMONICSKULLS);
				case "Crimson_Skull": return new ItemSprite(ItemSpriteSheet.EXOTIC_DEMONICSKULLS);
				case "Animation_Tower": return new ItemSprite(ItemSpriteSheet.SCROLL_ANIMATION);
				case "Gnoll_Trickster": return new ItemSprite(ItemSpriteSheet.MISSILE_HOLDER);
				case "DM201": return new ItemSprite(ItemSpriteSheet.EXOTIC_TOXIGGAS);
			}
		}
		if (page.isEmpty() || !isPageFound(page) || this != ADVENTURERS_GUIDE){
			if (pageIcon != null){
				return Icons.get(pageIcon);
			} else {
				return new ItemSprite(pageSprite);
			}
		} else {
			//special per-page visuals for guidebook
			switch (page){
				case Document.GUIDE_INTRO: default:
					return new ItemSprite(ItemSpriteSheet.MASTERY);
				case Document.GUIDE_PORTAL:
					return new ItemSprite(ItemSpriteSheet.SCROLL_TELEPORT);
				case Document.GUIDE_HERO:
					return new TowerGuard1Sprite();
				case Document.GUIDE_MOBS:
					return new GoblinSprite();
				case Document.GUIDE_TOWERS:
					return Icons.get(Icons.TOWER);
				case Document.GUIDE_SPELLS:
					return new ItemSprite( ItemSpriteSheet.HEROSPELL_SWIFT);
				case Document.GUIDE_FOOD:
					return new ItemSprite( ItemSpriteSheet.MEAT_PIE );
				case Document.GUIDE_DAMAGE:
					return new ItemSprite( ItemSpriteSheet.RUNIC_BLADE );
				case Document.GUIDE_SEARCHING:
					return Icons.get(Icons.MAGNIFY);
				case Document.GUIDE_SHOPKEEPER:
					return new ShopkeeperSprite();
				case Document.GUIDE_UPGRADES:
					return new ItemSprite(ItemSpriteSheet.EXOTIC_ENCHANTMENT);
				case Document.GUIDE_TIME:
					return new ItemSprite(ItemSpriteSheet.ARTIFACT_HOURGLASS);
				case Document.GUIDE_LEVELLING:
					return Icons.get(Icons.CHALLENGE_ON);
				case Document.GUIDE_POSITIONING:
					return new ItemSprite( ItemSpriteSheet.ARTIFACT_SANDALS);
				case Document.GUIDE_BOSSES:
					return new ChiefRatSprite();
				case Document.GUIDE_STRENGTH:
					return new ItemSprite( ItemSpriteSheet.POTION_STRENGTH );
			}
		}
	}

	private boolean loreDocument;
	public boolean isLoreDoc(){
		return loreDocument;
	}
	
	public String title(){
		return Messages.get( this, name() + ".title");
	}
	
	public String pageTitle( String page ){
		return Messages.get( this, name() + "." + page + ".title");
	}
	
	public String pageTitle( int pageIdx ){
		return pageTitle( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}
	
	public String pageBody( String page ){
		return Messages.get( this, name() + "." + page + ".body");
	}
	
	public String pageBody( int pageIdx ){
		return pageBody( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}

	public static final String GUIDE_INTRO          = "Intro";
	public static final String GUIDE_PORTAL = "Portal";
	public static final String GUIDE_HERO = "Hero";
	public static final String GUIDE_MOBS = "Mobs";
	public static final String GUIDE_TOWERS = "Towers";
	public static final String GUIDE_SPELLS = "Spells";
	public static final String GUIDE_FOOD           = "Food";
	public static final String GUIDE_DAMAGE      = "Damage";
	public static final String GUIDE_SEARCHING      = "Searching";
	public static final String GUIDE_SHOPKEEPER      = "Shopkeeper";
	public static final String GUIDE_UPGRADES      = "Upgrades";
	public static final String GUIDE_TIME      = "Time";
	public static final String GUIDE_LEVELLING      = "Levelling";
	public static final String GUIDE_POSITIONING     = "Positioning";
	public static final String GUIDE_BOSSES      = "Bosses";
	public static final String GUIDE_STRENGTH      = "Strength";

	public static final String KING_ATTRITION       = "attrition";

	//pages and default states
	public static void reloadValues(){
		boolean debug = DeviceCompat.isDebug();
		//hero gets these when guidebook is collected
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_INTRO,             READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_PORTAL,            READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_HERO,              READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_MOBS,              READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_TOWERS,            READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_SPELLS,            READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_FOOD,              READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_DAMAGE,            READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_SEARCHING,         READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_SHOPKEEPER,        READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_UPGRADES,          READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_TIME,              READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_LEVELLING,         READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_POSITIONING,       READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_BOSSES,            READ);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_STRENGTH,          READ);

		// Summoning reference: directly available to the player
		SUMMONING_GUIDE.pagesStates.put("Skulls", READ);
		SUMMONING_GUIDE.pagesStates.put("Phisonic", READ);
		SUMMONING_GUIDE.pagesStates.put("Elemental", READ);
		SUMMONING_GUIDE.pagesStates.put("Living_Earth", READ);
		SUMMONING_GUIDE.pagesStates.put("Candle_Ritual", READ);
		SUMMONING_GUIDE.pagesStates.put("Summoning_Trap", READ);
		SUMMONING_GUIDE.pagesStates.put("Rat_Legion", READ);
		SUMMONING_GUIDE.pagesStates.put("Demonic_Skull", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Offerings", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Berry", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Mystery", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Stewed", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Steak", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Frozen", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Ration", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Blandfruit", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Pasty", READ);
		SUMMONING_GUIDE.pagesStates.put("Food_Meat_Pie", READ);
		SUMMONING_GUIDE.pagesStates.put("Weapon_Offering", READ);
		SUMMONING_GUIDE.pagesStates.put("Armor_Offering", READ);
		SUMMONING_GUIDE.pagesStates.put("Dwarf_Token", READ);
		SUMMONING_GUIDE.pagesStates.put("Pickaxe", READ);
		SUMMONING_GUIDE.pagesStates.put("Elemental_Ambers", READ);
		SUMMONING_GUIDE.pagesStates.put("Shard", READ);
		SUMMONING_GUIDE.pagesStates.put("Gold_Ore", READ);
		SUMMONING_GUIDE.pagesStates.put("Skull", READ);
		SUMMONING_GUIDE.pagesStates.put("Shattered_Pot", READ);
		SUMMONING_GUIDE.pagesStates.put("Wisp_of_Light", READ);
		SUMMONING_GUIDE.pagesStates.put("Golem_Offering", READ);
		SUMMONING_GUIDE.pagesStates.put("Mirror_Image", READ);
		SUMMONING_GUIDE.pagesStates.put("Demonic_Skull", READ);
		SUMMONING_GUIDE.pagesStates.put("Crimson_Skull", READ);
		SUMMONING_GUIDE.pagesStates.put("Animation_Tower", READ);
		SUMMONING_GUIDE.pagesStates.put("Gnoll_Trickster", READ);
		SUMMONING_GUIDE.pagesStates.put("DM201", READ);


		//given in sewers
		ALCHEMY_GUIDE.pagesStates.put("Potions",                debug ? READ : NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Stones",                 debug ? READ : NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Energy_Food",            debug ? READ : NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Exotic_Potions",         debug ? READ : NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Exotic_Scrolls",         debug ? READ : NOT_FOUND);
		//given in prison
		ALCHEMY_GUIDE.pagesStates.put("Bombs",                  debug ? READ : NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Weapons",                debug ? READ : NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Brews_Elixirs",          debug ? READ : NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Spells",                 debug ? READ : NOT_FOUND);

		INTROS.pagesStates.put("Dungeon",                       READ);
		INTROS.pagesStates.put("Sewers",                     debug ||   SPDSettings.maxlevelunlocked()>1 ? READ : NOT_FOUND);
		INTROS.pagesStates.put("Prison",                     debug ||   SPDSettings.maxlevelunlocked()>5 ? READ : NOT_FOUND);
		INTROS.pagesStates.put("Caves",                      debug ||   SPDSettings.maxlevelunlocked()>10 ? READ : NOT_FOUND);
		INTROS.pagesStates.put("City",                       debug ||   SPDSettings.maxlevelunlocked()>15 ? READ : NOT_FOUND);
		INTROS.pagesStates.put("Halls",                      debug ||   SPDSettings.maxlevelunlocked()>20 ? READ : NOT_FOUND);

		RK_LOG.pagesStates.put("new_position",               debug ||   SPDSettings.maxlevelunlocked()>5 ? READ : NOT_FOUND);
		RK_LOG.pagesStates.put("dangerous",                  debug||   SPDSettings.maxlevelunlocked()>5 ? READ : NOT_FOUND);
		RK_LOG.pagesStates.put("crabs",                      debug||   SPDSettings.maxlevelunlocked()>5 ? READ : NOT_FOUND);
		RK_LOG.pagesStates.put("guild",                      debug||   SPDSettings.maxlevelunlocked()>5 ? READ : NOT_FOUND);
		RK_LOG.pagesStates.put("lost",                       debug||   SPDSettings.maxlevelunlocked()>5 ? READ : NOT_FOUND);
		RK_LOG.pagesStates.put("not_worth",                  debug||   SPDSettings.maxlevelunlocked()>5 ? READ : NOT_FOUND);

		PRISONER.pagesStates.put("journal",                  debug||  SPDSettings.maxlevelunlocked()>10 ? READ : NOT_FOUND);
		PRISONER.pagesStates.put("recruits",                 debug||  SPDSettings.maxlevelunlocked()>10 ? READ : NOT_FOUND);
		PRISONER.pagesStates.put("mines",                    debug||  SPDSettings.maxlevelunlocked()>10 ? READ : NOT_FOUND);
		PRISONER.pagesStates.put("rotberry",                 debug||  SPDSettings.maxlevelunlocked()>10 ? READ : NOT_FOUND);
		PRISONER.pagesStates.put("no_support",               debug||  SPDSettings.maxlevelunlocked()>10 ? READ : NOT_FOUND);
		PRISONER.pagesStates.put("letter",                   debug||  SPDSettings.maxlevelunlocked()>10 ? READ : NOT_FOUND);

		DM_LOG.pagesStates.put("log_1",                      debug||  SPDSettings.maxlevelunlocked()>15 ? READ : NOT_FOUND);
		DM_LOG.pagesStates.put("log_2",                      debug||  SPDSettings.maxlevelunlocked()>15 ? READ : NOT_FOUND);
		DM_LOG.pagesStates.put("log_10",                     debug||  SPDSettings.maxlevelunlocked()>15 ? READ : NOT_FOUND);
		DM_LOG.pagesStates.put("log_186",                    debug||  SPDSettings.maxlevelunlocked()>15 ? READ : NOT_FOUND);
		DM_LOG.pagesStates.put("log_195",                    debug||  SPDSettings.maxlevelunlocked()>15 ? READ : NOT_FOUND);
		DM_LOG.pagesStates.put("error_message",              debug||  SPDSettings.maxlevelunlocked()>15 ? READ : NOT_FOUND);

		COURTMAN.pagesStates.put("discovery",                debug||   SPDSettings.maxlevelunlocked()>20 ? READ : NOT_FOUND);
		COURTMAN.pagesStates.put("collapse",                 debug||   SPDSettings.maxlevelunlocked()>20 ? READ : NOT_FOUND);
		COURTMAN.pagesStates.put("bomb",                     debug||   SPDSettings.maxlevelunlocked()>20 ? READ : NOT_FOUND);
		COURTMAN.pagesStates.put("aftermath",                debug||   SPDSettings.maxlevelunlocked()>20 ? READ : NOT_FOUND);
		COURTMAN.pagesStates.put("heroes",                   debug||   SPDSettings.maxlevelunlocked()>20 ? READ : NOT_FOUND);
		COURTMAN.pagesStates.put("again",                    debug||   SPDSettings.maxlevelunlocked()>20 ? READ : NOT_FOUND);

		HALLS_KING.pagesStates.put("Rejection",              debug||  SPDSettings.maxlevelunlocked()>=25 ? READ : NOT_FOUND);
		HALLS_KING.pagesStates.put("amulet",                 debug||  SPDSettings.maxlevelunlocked()>=25 ? READ : NOT_FOUND);
		HALLS_KING.pagesStates.put("ritual",                 debug||  SPDSettings.maxlevelunlocked()>=25 ? READ : NOT_FOUND);
		HALLS_KING.pagesStates.put("nightmare",              debug||  SPDSettings.maxlevelunlocked()>=25 ? READ : NOT_FOUND);
		HALLS_KING.pagesStates.put("thing",                  debug||  SPDSettings.maxlevelunlocked()>=25 ? READ : NOT_FOUND);
		HALLS_KING.pagesStates.put(KING_ATTRITION,           debug||  SPDSettings.maxlevelunlocked()>=25 ? READ : NOT_FOUND);
	}
	static {
		reloadValues();
	}
	
	private static final String DOCUMENTS = "documents";
	
	public static void store( Bundle bundle ){
		
		Bundle docsBundle = new Bundle();
		
		for ( Document doc : values()){
			Bundle pagesBundle = new Bundle();
			boolean empty = true;
			for (String page : doc.pageNames()){
				if (doc.pagesStates.get(page) != NOT_FOUND){
					pagesBundle.put(page, doc.pagesStates.get(page));
					empty = false;
				}
			}
			if (!empty){
				docsBundle.put(doc.name(), pagesBundle);
			}
		}
		
		bundle.put( DOCUMENTS, docsBundle );
		
	}
	
	public static void restore( Bundle bundle ){
		
		if (!bundle.contains( DOCUMENTS )){
			return;
		}
		
		Bundle docsBundle = bundle.getBundle( DOCUMENTS );
		
		for ( Document doc : values()){
			if (docsBundle.contains(doc.name())){
				Bundle pagesBundle = docsBundle.getBundle(doc.name());

				for (String page : doc.pageNames()) {
					if (pagesBundle.contains(page)) {
						doc.pagesStates.put(page, pagesBundle.getInt(page));
					}
				}
			}
		}
	}
	
}
