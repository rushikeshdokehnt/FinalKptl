package com.kptl.constant;

public class ApiConstant {

	public static final String BASE = "/api/v1";
	
	
	//Main crudes
	
	public static final String ADD = "/add";
	public static final String UPDATE = "/update";
	public static final String DELETE = "/delete";
	public static final String LIST = "/list";
	
	//Auth
	
	public static final String AUTH = BASE+"/auth";
	public static final String REGISTER = "/register";
	public static final String LOGIN = "/login";
	public static final String REFRESH = "/refresh";
	public static final String LOGOUT = "/logout";

	// Tower Prediction Engine Modules
	public static final String PROJECT = BASE + "/project";
	public static final String DROPDOWN =   "/dropdown";
	public static final String HEALTH =   "/health";
	public static final String OVERVIEW =   "/overview";
	
	
	
	
	public static final String TOWERS = BASE + "/towers";
	public static final String TOWER_CLEARANCES = BASE + "/tower-clearances";
	public static final String TOWER_PROGRESS = BASE + "/tower-progress";
	public static final String TOWER_READINESS = BASE + "/tower-readiness";
	public static final String VENDORS_GANGS = BASE + "/vendors-gangs";
	public static final String MASTER = BASE + "/master";
	
	//Section
	public static final String SECTION = BASE + "/section";
	public static final String VIEW =  "/view";
	
	//Usecase APi
	public static final String USECASE = BASE + "/usecase";
	
	//Map
	public static final String MAP = BASE + "/map";
	
	//Dependacy
	public static final String DEPENDANCY = BASE + "/dependancy";
	
	//Rbac 
	public static final String RBAC = BASE + "/rbac";
	public static final String ADD_ROLE_USECASES ="/add-role-usecase";
	public static final String ROLE_USECASES ="/role-usecase";
	public static final String ROLE_LIST ="/role-list";
	
	public static final String PYTHON="/python";
	
	
	//Seven Day's plan
	public static final String PLAN="/plan";
}
