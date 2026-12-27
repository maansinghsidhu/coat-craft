package com.northfield.coatcraft.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CoatCraftDao {
    @Query("SELECT * FROM paint_inventory ORDER BY brand ASC, name ASC")
    fun observePaints(): Flow<List<PaintInventoryEntity>>

    @Query("SELECT * FROM paint_inventory ORDER BY brand ASC, name ASC")
    suspend fun getAllPaintsOnce(): List<PaintInventoryEntity>

    @Query("SELECT COUNT(*) FROM paint_inventory")
    suspend fun countPaints(): Int

    @Upsert
    suspend fun upsertPaints(items: List<PaintInventoryEntity>)

    @Upsert
    suspend fun upsertPaint(item: PaintInventoryEntity)

    @Transaction
    @Query("SELECT * FROM paint_recipes ORDER BY updatedAtEpochMs DESC, name ASC")
    fun observeRecipes(): Flow<List<RecipeWithSteps>>

    @Transaction
    @Query("SELECT * FROM paint_recipes ORDER BY updatedAtEpochMs DESC, name ASC")
    suspend fun getAllRecipesOnce(): List<RecipeWithSteps>

    @Query("SELECT COUNT(*) FROM paint_recipes")
    suspend fun countRecipes(): Int

    @Upsert
    suspend fun upsertRecipe(recipe: PaintRecipeEntity)

    @Upsert
    suspend fun upsertSteps(steps: List<RecipeStepEntity>)

    @Query("DELETE FROM recipe_steps WHERE recipeId = :recipeId")
    suspend fun deleteStepsForRecipe(recipeId: String)

    @Query("DELETE FROM paint_recipes WHERE id = :recipeId")
    suspend fun deleteRecipe(recipeId: String)

    @Transaction
    suspend fun saveRecipeWithSteps(
        recipe: PaintRecipeEntity,
        steps: List<RecipeStepEntity>,
    ) {
        upsertRecipe(recipe)
        deleteStepsForRecipe(recipe.id)
        if (steps.isNotEmpty()) {
            upsertSteps(steps)
        }
    }

    @Query("SELECT * FROM army_projects ORDER BY updatedAtEpochMs DESC, name ASC")
    fun observeSquads(): Flow<List<ArmyProjectEntity>>

    @Query("SELECT * FROM army_projects ORDER BY updatedAtEpochMs DESC, name ASC")
    suspend fun getAllSquadsOnce(): List<ArmyProjectEntity>

    @Query("SELECT COUNT(*) FROM army_projects")
    suspend fun countSquads(): Int

    @Upsert
    suspend fun upsertSquads(squads: List<ArmyProjectEntity>)

    @Upsert
    suspend fun upsertSquad(squad: ArmyProjectEntity)

    @Query("DELETE FROM army_projects WHERE id = :squadId")
    suspend fun deleteSquad(squadId: String)
}

@Database(
    entities = [
        PaintInventoryEntity::class,
        PaintRecipeEntity::class,
        RecipeStepEntity::class,
        ArmyProjectEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CoatCraftDatabase : RoomDatabase() {
    abstract fun coatCraftDao(): CoatCraftDao
}
