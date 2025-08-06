package fr.blackbalrog.oneblock.api.manager;

import java.util.*;

public class InvitationManager
{
	private Map<UUID, List<UUID>> invites;
	
	public InvitationManager()
	{
		this.invites = new HashMap<>();
	}
	
	public void invite(UUID owner, UUID invited)
	{
		if (!this.invites.containsKey(owner))
		{
			this.invites.put(owner, new ArrayList<>());
		}
		
		List<UUID> list = this.invites.get(owner);
		list.add(invited);
		this.invites.put(owner, list);
	}
	
	public boolean isInvited(UUID owner, UUID invited)
	{
		if (!this.invites.containsKey(owner))
		{
			this.invites.put(owner, new ArrayList<>());
		}
		return this.invites.get(owner).contains(invited);
	}
	
	/**
	 * Supprimer l'invitation
	 */
	public void remove(UUID owner, UUID invited)
	{
		List<UUID> listInvited = this.invites.get(owner);
		if (listInvited != null)
		{
			this.invites.get(owner).remove(invited);
		}
	}
	
	public List<UUID> getInvites(UUID owner)
	{
		return this.invites.get(owner);
	}
	
}
