using Microsoft.EntityFrameworkCore.Migrations;
using Microsoft.EntityFrameworkCore.Infrastructure;
using CampusCarpool.Infrastructure.Persistence;
#nullable disable


namespace CampusCarpool.Infrastructure.Migrations
{
    [DbContext(typeof(CampusCarpoolDbContext))]
    [Migration("20261209215323_permitiranimal")]
    public partial class PermitirAnimal : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.AddColumn<bool>(
                name: "PermitirAnimal",
                table: "Viagens",
                type: "bit",
                nullable: false,
                defaultValue: false);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropColumn(
                name: "PermitirAnimal",
                table: "Viagens");
        }
    }
}
