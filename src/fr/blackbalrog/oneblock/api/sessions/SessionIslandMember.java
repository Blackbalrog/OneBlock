package fr.blackbalrog.oneblock.api.sessions;


import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.listener.permission.Permissions;

import java.util.*;

public class SessionIslandMember
{

	private List<UUID> members;
	private Map<UUID, Role> membersRoleMap;
	private Map<UUID, Map<Permissions, Boolean>> permissionMember;
	
	public SessionIslandMember()
	{
		this.members = new ArrayList<>();
		this.membersRoleMap = new HashMap<>();
		this.permissionMember = new HashMap<>();
	}
	
	public void addMember(UUID member)
	{
		this.members.add(member);
	}
	
	public void removeMember(UUID member)
	{
		this.members.remove(member);
	}
	
	public List<UUID> getMembers()
	{
		return this.members;
	}
	
	public void setRole(UUID member, Role role)
	{
		this.membersRoleMap.put(member, role);
	}
	
	public Role getRole(UUID member)
	{
		return this.membersRoleMap.get(member);
	}
	
	public void setPermissionAccess(UUID member, Permissions permission, boolean access)
	{
		if (!this.permissionMember.containsKey(member))
		{
			this.permissionMember.put(member, new HashMap<>());
		}
		
		Map<Permissions, Boolean> memberPermissions = this.permissionMember.get(member);
		
		memberPermissions.put(permission, access);
	}
	
	public void removePermissionAccess(UUID member, Permissions permission)
	{
		if (this.permissionMember.containsKey(member) && this.permissionMember.get(member).containsKey(permission))
		{
			this.permissionMember.get(member).remove(permission);
		}
	}
	
	public boolean hasPermissionAccess(UUID member, Permissions permission)
	{
		if (this.members.contains(member))
		{
			if (this.permissionMember.containsKey(member))
			{
				Map<Permissions, Boolean> memberPermissions = this.permissionMember.get(member);
				return memberPermissions.getOrDefault(permission, false);
			}
		}
		else
		{
			return false;
		}
		return false;
	}
	
	
	public Map<UUID, Map<Permissions, Boolean>> getPermissionMemberMap()
	{
		return this.permissionMember;
	}
}